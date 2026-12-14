import { drizzle } from "drizzle-orm/sqlite-proxy";
import { environment } from "./environment";
import * as schema from "./schema";

export async function request<T>(body: unknown): Promise<T> {
  const response = await fetch(environment.DATABASE_URL, {
    method: "POST",
    headers: { "content-type": "application/json" },
    body: JSON.stringify(body),
  });
  if (!response.ok) {
    throw new Error(
      `D1 query failed: ${response.status} ${await response.text()}`,
    );
  }
  return (await response.json()) as T;
}

export async function execute(
  sql: string,
  params: unknown[] = [],
): Promise<unknown[][]> {
  const { rows } = await request<{ rows: unknown[][] }>({ sql, params });
  return rows;
}

export const database = drizzle(
  async (sql, params, method) => {
    const rows = await execute(sql, params);
    return { rows: method === "get" ? rows[0] : rows };
  },
  { schema },
);
