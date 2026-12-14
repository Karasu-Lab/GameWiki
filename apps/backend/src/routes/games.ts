import { Elysia, NotFoundError } from "elysia";
import { z } from "zod";
import type { CharacterSource } from "../data/games/source";
import { gameSchema } from "../game";
import type { AttributeRepository } from "../repository/attributes";
import type { GameRepository } from "../repository/games";
import type { ReactionRepository } from "../repository/reactions";
import { damageRichTextIdsFor } from "../rich_text";

export const games = (
  repository: GameRepository,
  sources: readonly CharacterSource[],
  reactions: readonly ReactionRepository[],
  attributeRepository: AttributeRepository,
) =>
  new Elysia({ prefix: "/api/v1/games" })
    .get("/", async () =>
      z.array(gameSchema).parse(
        (await repository.findAll()).flatMap((row) => {
          const source = sources.find(({ game }) => game === row.id);
          if (!source) {
            return [];
          }
          const reactionIds =
            reactions.find(({ game }) => game === row.id)?.richTextIds ?? [];
          return [
            {
              ...row,
              ...source.characterLevels,
              rarities: source.rarities,
              damageTypes: damageRichTextIdsFor(row.id).filter(
                (id) => !reactionIds.includes(id),
              ),
              reactionDamageTypes: reactionIds,
            },
          ];
        }),
      ),
    )
    .get(
      "/:game/reactions",
      async ({ params, query }) => {
        const reaction = reactions.find(({ game }) => game === params.game);
        if (!reaction) {
          throw new NotFoundError();
        }
        const keysById = new Map(
          (await attributeRepository.findByGame(params.game)).map(
            ({ id, key }) => [id, key],
          ),
        );
        const keys = query.attributes.flatMap((id) => keysById.get(id) ?? []);
        return reaction.resolve(keys);
      },
      {
        params: z.object({ game: z.string() }),
        query: z.object({
          attributes: z
            .union([z.string(), z.array(z.string())])
            .transform((value) =>
              (Array.isArray(value) ? value : [value]).flatMap((entry) =>
                entry.split(","),
              ),
            ),
        }),
      },
    );
