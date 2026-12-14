import { Elysia } from "elysia";
import { z } from "zod";
import { attributeSchema } from "../attribute";
import { language, languageQuerySchema } from "../language";
import type { AttributeRepository } from "../repository/attributes";

export const attributes = (games: string[], repository: AttributeRepository) =>
  new Elysia({ prefix: "/api/v1/attributes" })
    .use(language)
    .get(
      "/",
      async ({ query, language }) =>
        z
          .array(attributeSchema)
          .parse(await repository.findByGame(query.game, language)),
      {
        query: languageQuerySchema.extend({
          game: z
            .string()
            .default(games[0]!)
            .refine((game) => games.includes(game)),
        }),
      },
    );
