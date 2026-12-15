import { Elysia, NotFoundError } from "elysia";
import { z } from "zod";
import type { CharacterSource } from "../data/games/source";
import type { ImagePipeline } from "../images";
import { characterUpdateSchema } from "../game";
import { isRichTextInvalid, parseRichText } from "../rich_text";
import {
  language,
  languageQuerySchema,
  localeSchema,
  type Language,
} from "../language";
import { pagination, paginationQuerySchema } from "../pagination";
import type { AttributeRepository } from "../repository/attributes";
import type { CharacterTranslationRepository } from "../repository/character_translations";
import type { CharacterRepository } from "../repository/characters";
import type { ReactionRepository } from "../repository/reactions";
import type { SpecialGaugeRepository } from "../repository/special_gauges";
import type { StatRepository } from "../repository/stats";

export const characters = (
  repositories: CharacterRepository[],
  translationRepository: CharacterTranslationRepository,
  sources: CharacterSource[],
  attributeRepository: AttributeRepository,
  reactions: readonly ReactionRepository[],
  stats: readonly StatRepository[],
  specialGauges: SpecialGaugeRepository,
  images: ImagePipeline,
) => {
  const game = z
    .string()
    .refine(
      (game) =>
        repositories.some((repository) => repository.game === game) &&
        sources.some((source) => source.game === game),
    );

  const detail = async (id: string, language: Language) => {
    const character = await repositories[0]!.findById(id, language);
    if (!character) {
      throw new NotFoundError();
    }
    const [replaced] = await images.replace([character]);
    const repository = repositories.find(({ game }) => game === character.game);
    const status = (await repository?.findStatus(character.id)) ?? null;
    const enabledReactions =
      (await repository?.findReactions(character.id)) ?? null;
    const specialGauge = await specialGauges.findByCharacter(character.id);
    return { ...replaced, status, reactions: enabledReactions, specialGauge };
  };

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
    .get("/:id", ({ params, language }) => detail(params.id, language), {
      params: z.object({ id: z.string() }),
    })
    .put(
      "/:id",
      async ({ params, body, language, status }) => {
        const character = await repositories[0]!.findById(params.id, language);
        if (!character) {
          throw new NotFoundError();
        }
        const repository = repositories.find(
          ({ game }) => game === character.game,
        )!;
        if (body.status && !repository.supportsStatus) {
          return status(422, {
            ok: false,
            error: `status is not supported for ${character.game}`,
          });
        }
        const richTexts = [
          body.skill?.name,
          body.skill?.description,
          body.upperSkill?.name,
          body.upperSkill?.description,
          body.specialGauge?.description,
        ].flatMap((text) => (text === undefined ? [] : [parseRichText(text)]));
        const keysById = new Map(
          (await attributeRepository.findByGame(character.game)).map(
            ({ id, key }) => [id, key],
          ),
        );
        const reaction = reactions.find(({ game }) => game === character.game);
        if (
          body.reactions &&
          (!repository.supportsReactions ||
            body.reactions.some((id) => !reaction?.abilityIds.includes(id)))
        ) {
          return status(422, { ok: false, error: "invalid reactions" });
        }
        const enabledReactions = repository.supportsReactions
          ? new Set(
              body.reactions ?? (await repository.findReactions(character.id)),
            )
          : undefined;
        const context = {
          game: character.game,
          attributeKeys: keysById,
          reactions: reaction,
          stats: stats.find(({ game }) => game === character.game),
          enabledReactions,
        };
        if (
          richTexts.some((segments) => isRichTextInvalid(segments, context))
        ) {
          return status(422, { ok: false, error: "invalid rich text" });
        }
        if (body.name !== undefined) {
          await translationRepository.upsertName(
            character.id,
            language,
            body.name,
          );
        }
        await repository.updateSkills({
          id: character.id,
          skill: body.skill,
          upperSkill: body.upperSkill,
        });
        if (body.specialGauge) {
          await specialGauges.update(character.id, body.specialGauge);
        }
        if (body.reactions) {
          await repository.updateReactions(character.id, body.reactions);
        }
        if (body.thumbnail) {
          await repository.updateThumbnail(character.id, body.thumbnail);
        }
        if (body.status) {
          await repository.updateStatus(character.id, body.status);
        }
        return detail(character.id, language);
      },
      {
        params: z.object({ id: z.string() }),
        body: characterUpdateSchema,
      },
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
