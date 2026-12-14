import { Elysia } from "elysia";
import { z } from "zod";
import type { R2Storage } from "../storage";

export const characters = (storage: R2Storage) =>
  new Elysia({ prefix: "/characters" })
    .get(
      "/:id/:kind",
      async ({ params }) => {
        const object = await storage.read(
          `characters/${params.id}/${params.kind}`,
        );
        if (!object) {
          return new Response("Not Found", { status: 404 });
        }
        return new Response(object.body, {
          headers: {
            "content-type": object.type,
            "cache-control": "public, max-age=86400",
            "access-control-allow-origin": "*",
          },
        });
      },
      { params: imageParams() },
    )
    .put(
      "/:id/:kind",
      async ({ params, request }) => {
        await storage.put(
          `characters/${params.id}/${params.kind}`,
          await request.arrayBuffer(),
          request.headers.get("content-type") ?? "application/octet-stream",
        );
        return new Response(null, { status: 204 });
      },
      { params: imageParams(), parse: "none" },
    );

function imageParams() {
  return z.object({
    id: z.string().min(1),
    kind: z.enum(["icon", "thumbnail"]),
  });
}
