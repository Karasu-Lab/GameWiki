import { Elysia, NotFoundError } from "elysia";
import { z } from "zod";
import type { CharacterSource } from "../data/games/source";
import type { ImagePipeline } from "../images";
import { language, languageQuerySchema, localeSchema } from "../language";
import { pagination, paginationQuerySchema } from "../pagination";
import type { AttributeRepository } from "../repository/attributes";
import type { CharacterTranslationRepository } from "../repository/character_translations";
import type { CharacterRepository } from "../repository/characters";

export const characters = (
  repositories: CharacterRepository[],
  translationRepository: CharacterTranslationRepository,
  sources: CharacterSource[],
  attributeRepository: AttributeRepository,
  images: ImagePipeline,
) => {
  const game = z
    .string()
    .refine(
      (game) =>
        repositories.some((repository) => repository.game === game) &&
        sources.some((source) => source.game === game),
    );

  return new Elysia({ prefix: "/api/v1/characters" })
    .use(pagination)
    .use(language)
    .get(
      "/",
      async ({ query, pagination, paginated, language }) => {
        const repository =
          repositories.find(({ game }) => game === query.game) ??
          repositories[0]!;
        const { items, total } = await repository.search(
          query,
          language,
          pagination,
          query.game === undefined,
        );
        return paginated(await images.replace(items), total, pagination);
      },
      {
        query: paginationQuerySchema
          .extend(languageQuerySchema.shape)
          .extend({ game: game.optional() })
          .catchall(z.string()),
        paginate: true,
      },
    )
    .get(
      "/:id",
      async ({ params, language }) => {
        const character = await repositories[0]!.findById(params.id, language);
        if (!character) {
          throw new NotFoundError();
        }
        const [replaced] = await images.replace([character]);
        const status =
          (await repositories
            .find(({ game }) => game === character.game)
            ?.findStatus(character.id)) ?? null;
        return { ...replaced, status };
      },
      { params: z.object({ id: z.string() }) },
    )
    .post(
      "/",
      async ({ body }) => {
        const repository = repositories.find(({ game }) => game === body.game)!;
        const source = sources.find(({ game }) => game === body.game)!;
        const parsed = source.parseSnapshots(body.snapshots, body.details);
        const attributeIds = await attributeRepository.idsByKey(body.game);
        await repository.insertMany(
          parsed.characters.map(({ attribute, ...character }) => ({
            ...character,
            attributeId: attribute
              ? (attributeIds.get(attribute) ?? null)
              : null,
          })),
        );
        const ids = await repository.idsByExternalId();
        await translationRepository.insertMany(
          parsed.translations.map(({ externalId, ...translation }) => ({
            ...translation,
            characterId: ids.get(externalId)!,
          })),
        );
        const statuses =
          body.status === undefined ? [] : source.parseStatuses(body.status);
        await repository.insertStatuses(statuses, ids);
        return {
          characters: parsed.characters.length,
          translations: parsed.translations.length,
          statuses: statuses.length,
        };
      },
      {
        body: z.object({
          game,
          snapshots: z.partialRecord(localeSchema, z.unknown()),
          details: z.record(z.string(), z.unknown()).default({}),
          status: z.unknown().optional(),
        }),
      },
    );
};
