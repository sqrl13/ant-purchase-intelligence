import argon2 from "argon2";
import { SignJWT, jwtVerify } from "jose";
import type { Pool } from "pg";
import { opaqueToken, sha256 } from "./crypto.js";
import type { Config } from "./config.js";

export type Principal = { userId: string; email: string };
export class AuthService {
  private key: Uint8Array;
  constructor(private db: Pool, private config: Config) { this.key = new TextEncoder().encode(config.AUTH_JWT_SECRET); }
  async register(email: string, password: string, legalVersion: string) {
    if (this.config.NODE_ENV === "production" && legalVersion !== this.config.LEGAL_DOCUMENT_VERSION) throw new Error("LEGAL_VERSION_OUTDATED");
    const hash = await argon2.hash(password, { type: argon2.argon2id, memoryCost: 19456, timeCost: 2, parallelism: 1 });
    let result;
    try {
      result = await this.db.query<{ id: string }>("insert into app_users(email,password_hash,legal_version,legal_accepted_at) values($1,$2,$3,now()) returning id", [email, hash, legalVersion]);
    } catch (error) {
      if ((error as { code?: string }).code === "23505") throw new Error("EMAIL_ALREADY_REGISTERED");
      throw error;
    }
    return this.issue(result.rows[0]!.id, email);
  }
  async login(email: string, password: string) {
    const result = await this.db.query<{ id: string; password_hash: string }>("select id,password_hash from app_users where email=$1 and deleted_at is null", [email]);
    const user = result.rows[0];
    if (!user || !(await argon2.verify(user.password_hash, password))) throw new Error("INVALID_CREDENTIALS");
    return this.issue(user.id, email);
  }
  async refresh(token: string) {
    const tokenHash = sha256(token);
    const result = await this.db.query<{ user_id: string }>("update refresh_tokens set revoked_at=now() where token_hash=$1 and revoked_at is null and expires_at>now() returning user_id", [tokenHash]);
    const row = result.rows[0]; if (!row) throw new Error("INVALID_REFRESH_TOKEN");
    const user = await this.db.query<{ email: string }>("select email from app_users where id=$1 and deleted_at is null", [row.user_id]);
    if (!user.rows[0]) throw new Error("INVALID_REFRESH_TOKEN");
    return this.issue(row.user_id, user.rows[0].email);
  }
  async verify(bearer?: string): Promise<Principal> {
    if (!bearer?.startsWith("Bearer ")) throw new Error("UNAUTHORIZED");
    const { payload } = await jwtVerify(bearer.slice(7), this.key, { issuer: "ant-api", audience: "ant-mobile" });
    if (typeof payload.sub !== "string" || typeof payload.email !== "string") throw new Error("UNAUTHORIZED");
    return { userId: payload.sub, email: payload.email };
  }
  private async issue(userId: string, email: string) {
    const accessToken = await new SignJWT({ email }).setProtectedHeader({ alg: "HS256" }).setSubject(userId).setIssuer("ant-api").setAudience("ant-mobile").setIssuedAt().setExpirationTime(`${this.config.ACCESS_TOKEN_MINUTES}m`).sign(this.key);
    const refreshToken = opaqueToken();
    await this.db.query("insert into refresh_tokens(user_id,token_hash,expires_at) values($1,$2,now()+($3||' days')::interval)", [userId, sha256(refreshToken), this.config.REFRESH_TOKEN_DAYS]);
    return { userId, email, accessToken, refreshToken, expiresInSeconds: this.config.ACCESS_TOKEN_MINUTES * 60 };
  }
}
