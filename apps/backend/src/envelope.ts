import { Elysia, NotFoundError, ValidationError } from "elysia";
import { ZodError } from "zod";

export const envelope = new Elysia({ name: "envelope" })
  .onAfterHandle({ as: "global" }, ({ response }) => {
    if (response instanceof Response) {
      return response;
    }
    return { ok: true, data: response };
  })
  .onError({ as: "global" }, async ({ error, request, set }) => {
    if (error instanceof Response) {
      const body = await error.text();
      console.error(error.status, error.url, body);
      set.status = error.status;
      return { ok: false, error: body };
    }
    if (error instanceof NotFoundError) {
      console.error(
        error.status,
        request.method,
        new URL(request.url).pathname,
      );
    } else {
      console.error(error);
    }
    if (error instanceof ZodError) {
      return { ok: false, error: error.issues };
    }
    if (error instanceof ValidationError) {
      return { ok: false, error: error.all };
    }
    return {
      ok: false,
      error: error instanceof Error ? error.message : String(error),
    };
  });
