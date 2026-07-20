import { runMigrations } from "./migrate.js";

const applied = await runMigrations();
if (applied.length > 0) process.stdout.write(`Applied migrations: ${applied.join(", ")}\n`);
await import("./server.js");

