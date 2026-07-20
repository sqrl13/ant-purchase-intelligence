import Fastify from "fastify";
import helmet from "@fastify/helmet";
import multipart from "@fastify/multipart";
import rateLimit from "@fastify/rate-limit";
import pg from "pg";
import { createHash, randomUUID } from "node:crypto";
import { loadConfig, parseAllowedOrigins } from "./config.js";
import { AuthService, type Principal } from "./auth.js";
import { loginInput, registerInput, refreshInput, syncSnapshot, telemetryBatch, RECEIPT_EXTRACTION_VERSION } from "./contracts.js";
import { decryptJson, encryptJson } from "./crypto.js";
import { ReceiptVisionExtractor } from "./openai.js";
import { accountDeletionPage, privacyPolicyPage, termsPage } from "./legal.js";
import sharp from "sharp";
import { ZodError } from "zod";

declare module "fastify" { interface FastifyRequest { principal?: Principal } }
const config = loadConfig();
const db = new pg.Pool({ connectionString: config.DATABASE_URL, ssl: config.NODE_ENV === "production" ? { rejectUnauthorized: true } : undefined, max: 10 });
const auth = new AuthService(db, config);
const extractor = new ReceiptVisionExtractor(config.OPENAI_API_KEY, config.OPENAI_MODEL);
const syncKey = Buffer.from(config.SYNC_ENCRYPTION_KEY_BASE64, "base64");
const app = Fastify({ logger: { redact: ["req.headers.authorization", "req.body.password", "req.body.refreshToken"] }, bodyLimit: 73 * 1024 * 1024, requestIdHeader: "x-request-id", genReqId: () => randomUUID() });
const allowedOrigins = new Set(parseAllowedOrigins(config.ALLOWED_ORIGINS));

await app.register(helmet, { global: true });
await app.register(multipart, { limits: { files: 6, fileSize: 12 * 1024 * 1024, fields: 5, parts: 6 } });
await app.register(rateLimit, { max: 120, timeWindow: "1 minute", keyGenerator: request => request.ip });
app.addHook("onRequest", async (request, reply) => {
  const origin = request.headers.origin;
  if (!origin) return;
  if (!allowedOrigins.has(origin)) return reply.code(403).send({ data: null, error: { code: "ORIGIN_NOT_ALLOWED", message: "This browser origin is not allowed.", recoverable: false }, meta: { requestId: request.id } });
  reply.header("Access-Control-Allow-Origin", origin).header("Vary", "Origin").header("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS").header("Access-Control-Allow-Headers", "Authorization,Content-Type");
  if (request.method === "OPTIONS") return reply.code(204).send();
});

app.setErrorHandler((error, request, reply) => {
  const message = error instanceof Error ? error.message : "INTERNAL_ERROR";
  const expected = ["INVALID_CREDENTIALS", "INVALID_REFRESH_TOKEN", "UNAUTHORIZED", "LEGAL_VERSION_OUTDATED", "EMAIL_ALREADY_REGISTERED"].includes(message) || error instanceof ZodError;
  request.log[expected ? "info" : "error"]({ err: error, requestId: request.id }, "request failed");
  const authFailure = message === "UNAUTHORIZED" || message === "INVALID_CREDENTIALS" || message === "INVALID_REFRESH_TOKEN";
  const errorCode = error instanceof ZodError ? "VALIDATION_ERROR" : expected ? message : "INTERNAL_ERROR";
  const clientMessage = authFailure ? "The request could not be authenticated." : message === "LEGAL_VERSION_OUTDATED" ? "Please review the latest legal terms before creating an account." : message === "EMAIL_ALREADY_REGISTERED" ? "An account already exists for this email address." : error instanceof ZodError ? "The request contains invalid data." : "The request could not be completed.";
  reply.code(message === "UNAUTHORIZED" ? 401 : expected ? 400 : 500).send({ data: null, error: { code: errorCode, message: clientMessage, recoverable: expected }, meta: { requestId: request.id } });
});
const protectedRoute = async (request: Parameters<typeof auth.verify>[0] extends never ? never : any) => { request.principal = await auth.verify(request.headers.authorization); };

app.get("/health", async () => ({ data: { status: "ok" }, error: null, meta: {} }));
app.get("/ready", async (_request, reply) => {
  try { await db.query("select 1"); return { data: { status: "ready" }, error: null, meta: {} }; }
  catch { return reply.code(503).send({ data: null, error: { code: "DATABASE_UNAVAILABLE", message: "Service is not ready.", recoverable: true }, meta: {} }); }
});
app.get("/legal/privacy", async (_request, reply) => reply.type("text/html; charset=utf-8").send(privacyPolicyPage(config)));
app.get("/legal/terms", async (_request, reply) => reply.type("text/html; charset=utf-8").send(termsPage(config)));
app.get("/legal/delete-account", async (_request, reply) => reply.type("text/html; charset=utf-8").send(accountDeletionPage(config)));
app.post("/api/auth/register", { config: { rateLimit: { max: 5, timeWindow: "15 minutes" } } }, async request => {
  const body = registerInput.parse(request.body); return { data: await auth.register(body.email, body.password, body.legalVersion), error: null, meta: {} };
});
app.post("/api/auth/login", { config: { rateLimit: { max: 10, timeWindow: "15 minutes" } } }, async request => {
  const body = loginInput.parse(request.body); return { data: await auth.login(body.email, body.password), error: null, meta: {} };
});
app.post("/api/auth/refresh", async request => { const body = refreshInput.parse(request.body); return { data: await auth.refresh(body.refreshToken), error: null, meta: {} }; });

app.post("/api/receipts/extract", { preHandler: protectedRoute, config: { rateLimit: { max: 20, timeWindow: "1 hour" } } }, async (request, reply) => {
  const allowed = new Set(["image/jpeg", "image/png", "image/webp", "application/pdf"]);
  const documents: Array<{ bytes: Buffer; mime: string; filename: string }> = [];
  const documentHash = createHash("sha256");
  for await (const upload of request.files()) {
    if (!allowed.has(upload.mimetype)) return reply.code(415).send({ data: null, error: { code: "UNSUPPORTED_DOCUMENT", message: "Use JPEG, PNG, WebP or PDF.", recoverable: true }, meta: {} });
    const bytes = await upload.toBuffer();
    documentHash.update(upload.mimetype).update(Buffer.from([0])).update(bytes).update(Buffer.from([0xff]));
    const jpeg = bytes[0] === 0xff && bytes[1] === 0xd8, png = bytes.subarray(0, 8).equals(Buffer.from([137,80,78,71,13,10,26,10])), webp = bytes.subarray(8, 12).toString() === "WEBP", pdf = bytes.subarray(0, 5).toString() === "%PDF-";
    if (!(jpeg || png || webp || pdf) || (upload.mimetype === "application/pdf") !== pdf) return reply.code(415).send({ data: null, error: { code: "INVALID_DOCUMENT", message: "The file content does not match a supported receipt document.", recoverable: true }, meta: {} });
    if (pdf) documents.push({ bytes, mime: "application/pdf", filename: `receipt-${documents.length + 1}.pdf` });
    else {
      const prepared = await sharp(bytes, { failOn: "warning", limitInputPixels: 40_000_000 }).rotate().resize({ width: 2048, height: 2048, fit: "inside", withoutEnlargement: true }).jpeg({ quality: 88, mozjpeg: true }).toBuffer();
      documents.push({ bytes: prepared, mime: "image/jpeg", filename: `receipt-${documents.length + 1}.jpg` });
    }
  }
  if (documents.length === 0) return reply.code(400).send({ data: null, error: { code: "DOCUMENT_REQUIRED", message: "At least one receipt image or PDF is required.", recoverable: true }, meta: {} });
  if (documents.some(document => document.mime === "application/pdf") && documents.length > 1) return reply.code(400).send({ data: null, error: { code: "PDF_MUST_BE_SINGLE", message: "Process a PDF on its own, or upload ordered images.", recoverable: true }, meta: {} });
  const idempotencyKey = documentHash.update(RECEIPT_EXTRACTION_VERSION).digest("hex"), userId = request.principal!.userId;
  const cached = await db.query<{ result: unknown }>("select result from receipt_extraction_results where user_id=$1 and idempotency_key=$2 and expires_at>now()", [userId, idempotencyKey]);
  if (cached.rows[0]) {
    request.log.info({ userIdHash: userId.slice(0, 8), sourceCount: documents.length, cacheHit: true }, "receipt extraction cache hit");
    return cached.rows[0].result;
  }
  const started = performance.now(); const data = await extractor.extract(documents);
  await db.query("insert into receipt_extraction_results(user_id,idempotency_key,source_count,extraction_version,result) values($1,$2,$3,$4,$5) on conflict(user_id,idempotency_key) do nothing", [userId, idempotencyKey, documents.length, data.extractionVersion, data]);
  request.log.info({ userIdHash: userId.slice(0, 8), durationMs: Math.round(performance.now() - started), itemCount: data.items.length, sourceCount: documents.length, cacheHit: false }, "receipt extraction completed");
  return data;
});

app.put("/api/sync", { preHandler: protectedRoute }, async request => {
  const snapshot = syncSnapshot.parse(request.body), encrypted = encryptJson(snapshot, syncKey), userId = request.principal!.userId;
  const result = await db.query<{ revision: string }>(`insert into sync_snapshots(user_id,revision,device_id,ciphertext,nonce,auth_tag) values($1,$2,$3,$4,$5,$6)
    on conflict(user_id) do update set revision=excluded.revision,device_id=excluded.device_id,ciphertext=excluded.ciphertext,nonce=excluded.nonce,auth_tag=excluded.auth_tag,updated_at=now()
    where sync_snapshots.revision < excluded.revision returning revision`, [userId, snapshot.revision, snapshot.deviceId, encrypted.ciphertext, encrypted.nonce, encrypted.tag]);
  if (!result.rows[0]) return { data: { accepted: false, reason: "STALE_REVISION" }, error: null, meta: {} };
  return { data: { accepted: true, revision: Number(result.rows[0].revision) }, error: null, meta: {} };
});
app.get("/api/sync", { preHandler: protectedRoute }, async request => {
  const result = await db.query<{ ciphertext: Buffer; nonce: Buffer; auth_tag: Buffer }>("select ciphertext,nonce,auth_tag from sync_snapshots where user_id=$1", [request.principal!.userId]);
  const row = result.rows[0]; return { data: row ? decryptJson(row.ciphertext, row.nonce, row.auth_tag, syncKey) : null, error: null, meta: {} };
});
app.post("/api/telemetry", { preHandler: protectedRoute }, async request => {
  const batch = telemetryBatch.parse(request.body); for (const event of batch.events) await db.query("insert into telemetry_events(id,user_id,event_type,name,occurred_at,attributes) values($1,$2,$3,$4,$5,$6) on conflict do nothing", [event.id, request.principal!.userId, event.type, event.name, event.occurredAt, event.attributes]);
  return { data: { accepted: batch.events.length }, error: null, meta: {} };
});
app.get("/api/account/export", { preHandler: protectedRoute }, async request => {
  const userId = request.principal!.userId, user = await db.query("select id,email,created_at,legal_version,legal_accepted_at from app_users where id=$1", [userId]), snapshot = await db.query<{ ciphertext: Buffer; nonce: Buffer; auth_tag: Buffer }>("select ciphertext,nonce,auth_tag from sync_snapshots where user_id=$1", [userId]);
  const row = snapshot.rows[0]; return { data: { account: user.rows[0], snapshot: row ? decryptJson(row.ciphertext, row.nonce, row.auth_tag, syncKey) : null }, error: null, meta: {} };
});
app.delete("/api/account", { preHandler: protectedRoute }, async request => {
  const userId = request.principal!.userId, client = await db.connect();
  try { await client.query("begin"); await client.query("insert into deletion_requests(user_id) values($1)", [userId]); await client.query("delete from app_users where id=$1", [userId]); await client.query("commit"); } catch (e) { await client.query("rollback"); throw e; } finally { client.release(); }
  return { data: { deleted: true }, error: null, meta: {} };
});

const shutdown = async () => { await app.close(); await db.end(); };
process.on("SIGTERM", shutdown); process.on("SIGINT", shutdown);
await app.listen({ port: config.PORT, host: "0.0.0.0" });
