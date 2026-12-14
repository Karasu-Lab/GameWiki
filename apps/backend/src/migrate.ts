import { migrate } from "drizzle-orm/sqlite-proxy/migrator";
import { fileURLToPath } from "node:url";
import { database, request } from "./database";

await migrate(
  database,
  async (queries) => {
    if (queries.length > 0) {
      await request({ batch: queries.map((sql) => ({ sql })) });
    }
  },
  { migrationsFolder: fileURLToPath(new URL("../drizzle", import.meta.url)) },
);
