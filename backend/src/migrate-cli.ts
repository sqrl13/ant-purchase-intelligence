import { runMigrations } from "./migrate.js";

const applied = await runMigrations();
process.stdout.write(applied.length === 0 ? "Database schema is current.\n" : `Applied migrations: ${applied.join(", ")}\n`);

