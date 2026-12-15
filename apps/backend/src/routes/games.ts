import { Elysia, NotFoundError } from "elysia";
import { z } from "zod";
import type { CharacterSource } from "../data/games/source";
import { gameSchema, statUnits } from "../game";
import type { AttributeRepository } from "../repository/attributes";
import type { CharacterRepository } from "../repository/characters";
import type { GameRepository } from "../repository/games";
import type { ReactionRepository } from "../repository/reactions";
import type { StatRepository } from "../repository/stats";
import { damageRichTextIdsFor } from "../rich_text";

export const games = (
  repository: GameRepository,
  sources: readonly CharacterSource[],
  reactions: readonly ReactionRepository[],
  attributeRepository: AttributeRepository,
  characterRepositories: readonly CharacterRepository[],
  stats: readonly StatRepository[],
) =>
  new Elysia({ prefix: "/api/v1/games" })
    .get("/", async () =>
      z.array(gameSchema).parse(
        (await repository.findAll()).flatMap((row) => {
          const source = sources.find(({ game }) => game === row.id);
          if (!source) {
            return [];
          }
          const reaction = reactions.find(({ game }) => game === row.id);
          const abilityIds = reaction?.abilityIds ?? [];
          const abilityRichTextIds = reaction?.abilityRichTextIds ?? [];
          return [
            {
              ...row,
              ...source.characterLevels,
              stats: (
                stats.find(({ game }) => game === row.id)?.statIds ?? []
              ).map((id) => ({ id, unit: statUnits[id] })),
              skillCategories: characterRepositories.find(
                ({ game }) => game === row.id,
              )?.skillCategories ?? { skill: null, upperSkill: null },
              rarities: source.rarities,
              damageTypes: damageRichTextIdsFor(row.id).filter(
                (id) => !abilityRichTextIds.includes(id),
              ),
              reactionDamageTypes: abilityIds,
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
