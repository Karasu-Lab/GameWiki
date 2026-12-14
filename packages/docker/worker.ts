interface D1Statement {
  bind(...params: unknown[]): D1Statement;
  raw(): Promise<unknown[][]>;
  all(): Promise<{ results: unknown[] }>;
}

interface D1Like {
  prepare(sql: string): D1Statement;
  batch(statements: D1Statement[]): Promise<{ results: unknown[] }[]>;
}

interface Env {
  DB: D1Like;
}

interface Query {
  sql: string;
  params?: unknown[];
}

type QueryRequest =
  | (Query & { mode?: "raw" | "all" })
  | { batch: Query[] };

export default {
  async fetch(request: Request, env: Env): Promise<Response> {
    if (request.method !== "POST") {
      return new Response("Method Not Allowed", { status: 405 });
    }
    const body = (await request.json()) as QueryRequest;
    try {
      if ("batch" in body) {
        const results = await env.DB.batch(
          body.batch.map(({ sql, params = [] }) =>
            env.DB.prepare(sql).bind(...params),
          ),
        );
        return Response.json({ results });
      }
      const { sql, params = [], mode = "raw" } = body;
      const statement = env.DB.prepare(sql).bind(...params);
      if (mode === "all") {
        const { results } = await statement.all();
        return Response.json({ rows: results });
      }
      return Response.json({ rows: await statement.raw() });
    } catch (error) {
      const message = error instanceof Error ? error.message : String(error);
      return Response.json({ error: message }, { status: 400 });
    }
  },
};
