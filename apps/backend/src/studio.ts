import { startStudioSQLiteServer } from "drizzle-kit/api";
import { request } from "./database";
import { environment } from "./environment";
import * as schema from "./schema";

interface Statement {
  sql: string;
  params: unknown[];
  bind(...params: unknown[]): Statement;
  raw(): Promise<unknown[][]>;
  all(): Promise<{ results: unknown[] }>;
  run(): Promise<{ results: unknown[] }>;
}

const statement = (sql: string, params: unknown[] = []): Statement => ({
  sql,
  params,
  bind: (...bound) => statement(sql, bound),
  raw: async () =>
    (await request<{ rows: unknown[][] }>({ sql, params, mode: "raw" })).rows,
  all: async () => ({
    results: (await request<{ rows: unknown[] }>({ sql, params, mode: "all" }))
      .rows,
  }),
  run: async () => ({
    results: (await request<{ rows: unknown[] }>({ sql, params, mode: "all" }))
      .rows,
  }),
});

const binding = {
  prepare: (sql: string) => statement(sql),
  batch: async (statements: Statement[]) =>
    (
      await request<{ results: { results: unknown[] }[] }>({
        batch: statements.map(({ sql, params }) => ({ sql, params })),
      })
    ).results,
};

await startStudioSQLiteServer(
  schema,
  { driver: "d1", binding: binding as never },
  { port: environment.STUDIO_PORT },
);

console.log(
  `Open https://local.drizzle.studio?port=${environment.STUDIO_PORT}`,
);
