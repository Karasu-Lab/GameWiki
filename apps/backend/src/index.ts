import { Elysia } from "elysia";
import { execute } from "./database";
import { environment } from "./environment";

const app = new Elysia()
  .get("/", () => "GameWiki Backend")
  .get("/health", async () => {
    const rows = await execute("SELECT 1 AS ok");
    return { database: rows[0]?.[0] === 1 };
  })
  .listen(environment.PORT);

console.log(`Listening on ${app.server?.url}`);
