import { Elysia } from "elysia";
import { z } from "zod";
import { attributeSchema } from "../attribute";
import type { AttributeRepository } from "../repository/attributes";

export const attributes = (games: string[], repository: AttributeRepository) =>
  new Elysia({ prefix: "/api/v1/attributes" }).get(
    "/",
    async ({ query }) =>
      z.array(attributeSchema).parse(await repository.findByGame(query.game)),
    {
      query: z.object({
        game: z
          .string()
          .default(games[0]!)
          .refine((game) => games.includes(game)),
      }),
    },
  );
