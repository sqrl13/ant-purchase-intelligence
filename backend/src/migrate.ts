import { createHash } from "node:crypto";
import { readFile, readdir } from "node:fs/promises";
import { resolve } from "node:path";
import pg from "pg";

export async function runMigrations(databaseUrl = process.env.DATABASE_URL, directory = resolve(process.cwd(), "migrations")): Promise<string[]> {
  if (!databaseUrl) throw new Error("DATABASE_URL is required before migrations can run.");
  const pool = new pg.Pool({ connectionString: databaseUrl, max: 1 });
  const client = await pool.connect();
  const applied: string[] = [];
  try {
    await client.query("select pg_advisory_lock(398417253)");
    await client.query("create table if not exists schema_migrations(filename text primary key, checksum char(64) not null, applied_at timestamptz not null default now())");
    const files = (await readdir(directory)).filter(name => /^\d+_[a-z0-9_]+\.sql$/.test(name)).sort();
    for (const filename of files) {
      const sql = await readFile(resolve(directory, filename), "utf8");
      const checksum = createHash("sha256").update(sql).digest("hex");
      const existing = await client.query<{ checksum: string }>("select checksum from schema_migrations where filename=$1", [filename]);
      if (existing.rows[0]) {
        if (existing.rows[0].checksum !== checksum) throw new Error(`Migration ${filename} changed after being applied.`);
        continue;
      }
      await client.query("begin");
      try {
        await client.query(sql);
        await client.query("insert into schema_migrations(filename,checksum) values($1,$2)", [filename, checksum]);
        await client.query("commit");
        applied.push(filename);
      } catch (error) {
        await client.query("rollback");
        throw error;
      }
    }
    return applied;
  } finally {
    await client.query("select pg_advisory_unlock(398417253)").catch(() => undefined);
    client.release();
    await pool.end();
  }
}

