import { migrate } from "drizzle-orm/sqlite-proxy/migrator";
import { fileURLToPath } from "node:url";
import { database, execute } from "./database";

await migrate(
  database,
  async (queries) => {
    for (const query of queries) {
      await execute(query);
    }
  },
  { migrationsFolder: fileURLToPath(new URL("../drizzle", import.meta.url)) },
);
