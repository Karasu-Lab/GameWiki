import { drizzle } from "drizzle-orm/sqlite-proxy";
import { environment } from "./environment";
import * as schema from "./schema";

export async function execute(
  sql: string,
  params: unknown[] = [],
): Promise<unknown[][]> {
  const response = await fetch(environment.DATABASE_URL, {
    method: "POST",
    headers: { "content-type": "application/json" },
    body: JSON.stringify({ sql, params }),
  });
  if (!response.ok) {
    throw new Error(
      `D1 query failed: ${response.status} ${await response.text()}`,
    );
  }
  const { rows } = (await response.json()) as { rows: unknown[][] };
  return rows;
}

export const database = drizzle(
  async (sql, params, method) => {
    const rows = await execute(sql, params);
    return { rows: method === "get" ? rows[0] : rows };
  },
  { schema },
);
