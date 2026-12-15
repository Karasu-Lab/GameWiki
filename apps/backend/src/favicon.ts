import { Elysia } from "elysia";

export const favicon = new Elysia({ name: "favicon" }).get(
  "/favicon.ico",
  () =>
    new Response(Bun.file(new URL("../public/favicon.png", import.meta.url))),
);
