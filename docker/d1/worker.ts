interface D1Like {
  prepare(sql: string): {
    bind(...params: unknown[]): { raw(): Promise<unknown[][]> };
  };
}

interface Env {
  DB: D1Like;
}

interface QueryRequest {
  sql: string;
  params?: unknown[];
}

export default {
  async fetch(request: Request, env: Env): Promise<Response> {
    if (request.method !== "POST") {
      return new Response("Method Not Allowed", { status: 405 });
    }
    const { sql, params = [] } = (await request.json()) as QueryRequest;
    try {
      const rows = await env.DB.prepare(sql)
        .bind(...params)
        .raw();
      return Response.json({ rows });
    } catch (error) {
      const message = error instanceof Error ? error.message : String(error);
      return Response.json({ error: message }, { status: 400 });
    }
  },
};
