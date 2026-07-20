import test from "node:test";
import assert from "node:assert/strict";
import { loadConfig, parseAllowedOrigins } from "../src/config.js";
import { registerInput } from "../src/contracts.js";
import { accountDeletionPage, privacyPolicyPage } from "../src/legal.js";

const base = {
  DATABASE_URL: "postgres://user:password@localhost:5432/ant",
  OPENAI_API_KEY: "test-key",
  AUTH_JWT_SECRET: "01234567890123456789012345678901",
  SYNC_ENCRYPTION_KEY_BASE64: Buffer.alloc(32, 9).toString("base64"),
};

test("production requires complete public legal and browser-origin configuration", () => {
  assert.throws(() => loadConfig({ ...base, NODE_ENV: "production" }));
  const config = loadConfig({
    ...base, NODE_ENV: "production", ALLOWED_ORIGINS: "https://app.ant.example, https://admin.ant.example",
    PRIVACY_POLICY_URL: "https://api.ant.example/legal/privacy", TERMS_URL: "https://api.ant.example/legal/terms", ACCOUNT_DELETION_URL: "https://api.ant.example/legal/delete-account",
    LEGAL_DOCUMENT_VERSION: "2026-07-18", LEGAL_ENTITY_NAME: "ANT Labs S.L.", LEGAL_TAX_ID: "B12345678", LEGAL_ADDRESS: "Calle Example 1, Madrid",
    LEGAL_PRIVACY_EMAIL: "privacy@ant.example", LEGAL_SUPPORT_EMAIL: "support@ant.example", DATA_HOSTING_COUNTRY: "Spain", DATA_HOSTING_PROVIDER: "Example Cloud",
  });
  assert.deepEqual(parseAllowedOrigins(config.ALLOWED_ORIGINS), ["https://app.ant.example", "https://admin.ant.example"]);
  assert.match(privacyPolicyPage(config), /ANT Labs S\.L\./);
  assert.match(accountDeletionPage(config), /Eliminar cuenta/);
});

test("registration requires a legal version while login credentials remain minimal", () => {
  assert.throws(() => registerInput.parse({ email: "person@example.com", password: "password-with-12" }));
  assert.equal(registerInput.parse({ email: "PERSON@example.com", password: "password-with-12", legalVersion: "2026-07-18" }).email, "person@example.com");
});

test("the default extraction model is the GPT-5.6 alias", () => {
  assert.equal(loadConfig(base).OPENAI_MODEL, "gpt-5.6");
});
