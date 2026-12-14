import { Elysia } from "elysia";

export const cors = (origin: string) =>
  new Elysia({ name: "cors" }).onRequest(({ request, set }) => {
    set.headers["access-control-allow-origin"] = origin;
    set.headers["access-control-allow-private-network"] = "true";
    if (request.method === "OPTIONS") {
      return new Response(null, {
        status: 204,
        headers: {
          "access-control-allow-origin": origin,
          "access-control-allow-private-network": "true",
          "access-control-allow-methods": "GET, POST, PUT, OPTIONS",
          "access-control-allow-headers":
            request.headers.get("access-control-request-headers") ??
            "content-type",
        },
      });
    }
  });
