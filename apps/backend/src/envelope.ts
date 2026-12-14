import { Elysia } from "elysia";
import { ZodError } from "zod";

export const envelope = new Elysia({ name: "envelope" })
  .onAfterHandle({ as: "global" }, ({ response }) => {
    if (response instanceof Response) {
      return response;
    }
    return { ok: true, data: response };
  })
  .onError({ as: "global" }, async ({ code, error, set }) => {
    if (error instanceof Response) {
      const body = await error.text();
      console.error(error.status, error.url, body);
      set.status = error.status;
      return { ok: false, error: body };
    }
    console.error(error);
    if (error instanceof ZodError) {
      return { ok: false, error: error.issues };
    }
    if (code === "VALIDATION") {
      return { ok: false, error: error.all };
    }
    return {
      ok: false,
      error: error instanceof Error ? error.message : String(error),
    };
  });
