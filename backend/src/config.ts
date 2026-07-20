import { z } from "zod";

const httpsUrl = z.string().url().refine(value => new URL(value).protocol === "https:", "must use HTTPS");
const placeholder = /(^|\.)example\.(com|invalid)$/i;
const isPublicHttpsUrl = (value: string) => {
  try { const url = new URL(value); return url.protocol === "https:" && Boolean(url.hostname) && !placeholder.test(url.hostname); } catch { return false; }
};

const schema = z.object({
  NODE_ENV: z.enum(["development", "test", "production"]).default("development"),
  PORT: z.coerce.number().int().min(1).max(65535).default(8080),
  DATABASE_URL: z.string().url(),
  OPENAI_API_KEY: z.string().min(1),
  OPENAI_MODEL: z.string().min(1).default("gpt-5.6"),
  AUTH_JWT_SECRET: z.string().min(32),
  SYNC_ENCRYPTION_KEY_BASE64: z.string().min(40),
  ACCESS_TOKEN_MINUTES: z.coerce.number().int().min(5).max(60).default(15),
  REFRESH_TOKEN_DAYS: z.coerce.number().int().min(1).max(90).default(30),
  ALLOWED_ORIGINS: z.string().default(""),
  PRIVACY_POLICY_URL: httpsUrl.default("https://example.invalid/privacy"),
  TERMS_URL: httpsUrl.default("https://example.invalid/terms"),
  ACCOUNT_DELETION_URL: httpsUrl.default("https://example.invalid/delete-account"),
  LEGAL_DOCUMENT_VERSION: z.string().min(1).max(100).default("unpublished"),
  LEGAL_ENTITY_NAME: z.string().min(1).max(200).default("UNPUBLISHED"),
  LEGAL_TAX_ID: z.string().min(1).max(100).default("UNPUBLISHED"),
  LEGAL_ADDRESS: z.string().min(1).max(500).default("UNPUBLISHED"),
  LEGAL_PRIVACY_EMAIL: z.string().email().default("privacy@example.invalid"),
  LEGAL_SUPPORT_EMAIL: z.string().email().default("support@example.invalid"),
  DATA_HOSTING_COUNTRY: z.string().min(1).max(100).default("UNPUBLISHED"),
  DATA_HOSTING_PROVIDER: z.string().min(1).max(200).default("UNPUBLISHED"),
}).superRefine((config, context) => {
  if (config.NODE_ENV !== "production") return;
  const requiredUrls = ["PRIVACY_POLICY_URL", "TERMS_URL", "ACCOUNT_DELETION_URL"] as const;
  requiredUrls.forEach(key => { if (!isPublicHttpsUrl(config[key])) context.addIssue({ code: "custom", path: [key], message: "must be a public non-placeholder HTTPS URL in production" }); });
  const requiredValues = ["LEGAL_DOCUMENT_VERSION", "LEGAL_ENTITY_NAME", "LEGAL_TAX_ID", "LEGAL_ADDRESS", "DATA_HOSTING_COUNTRY", "DATA_HOSTING_PROVIDER"] as const;
  requiredValues.forEach(key => { if (config[key] === "UNPUBLISHED" || config[key] === "unpublished") context.addIssue({ code: "custom", path: [key], message: "must be configured in production" }); });
  if (config.LEGAL_PRIVACY_EMAIL.endsWith("@example.invalid") || config.LEGAL_SUPPORT_EMAIL.endsWith("@example.invalid")) context.addIssue({ code: "custom", message: "legal contact emails must be configured in production" });
  const origins = parseAllowedOrigins(config.ALLOWED_ORIGINS);
  if (origins.length === 0 || origins.some(origin => !isPublicHttpsUrl(origin))) context.addIssue({ code: "custom", path: ["ALLOWED_ORIGINS"], message: "must contain one or more public HTTPS origins in production" });
});

export type Config = z.infer<typeof schema>;
export function loadConfig(source: NodeJS.ProcessEnv = process.env): Config {
  const config = schema.parse(source);
  const key = Buffer.from(config.SYNC_ENCRYPTION_KEY_BASE64, "base64");
  if (key.length !== 32) throw new Error("SYNC_ENCRYPTION_KEY_BASE64 must decode to exactly 32 bytes");
  return config;
}

export function parseAllowedOrigins(value: string): string[] {
  return [...new Set(value.split(",").map(item => item.trim()).filter(Boolean))];
}
