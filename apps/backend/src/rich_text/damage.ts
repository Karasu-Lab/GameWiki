import { z } from "zod";
import type { AttributeSegment } from "./attribute";
import {
  RichTextDefinition,
  type RichTextContext,
  type SegmentBase,
} from "./definition";

const damageTypes = {
  "damage-area": { damageType: "area" },
  "damage-wide": { damageType: "wide" },
  "damage-local": { damageType: "local" },
  "damage-homing": { damageType: "homing" },
  "damage-lunar": { damageType: "lunar", game: "genshin-impact" },
  "damage-star-electro": { damageType: "star-electro", game: "genshin-impact" },
} as const;

const damageIds = Object.keys(damageTypes) as [
  keyof typeof damageTypes,
  ...(keyof typeof damageTypes)[],
];

const damageSchema = z
  .object({
    richTextId: z.enum(damageIds),
    value: z
      .string()
      .regex(/^(\d+(\.\d+)?)?(,-?\d+(\.\d+)?)?$/)
      .transform((value) => {
        const [percent = "", extra] = value.split(",");
        return {
          ...(percent === "" ? {} : { percent: Number(percent) }),
          ...(extra === undefined ? {} : { extra: Number(extra) }),
        };
      })
      .pipe(
        z.object({
          percent: z.number().min(0).max(100000).optional(),
          extra: z.number().optional(),
        }),
      ),
  })
  .transform(({ richTextId, value }) => ({
    type: "damage" as const,
    richTextId,
    damageType: damageTypes[richTextId].damageType,
    ...value,
  }));

export type DamageSegment = z.infer<typeof damageSchema>;

const gameOf = (richTextId: keyof typeof damageTypes): string | undefined => {
  const entry = damageTypes[richTextId];
  return "game" in entry ? entry.game : undefined;
};

const precedingAttributeIds = (
  segments: readonly SegmentBase[],
  index: number,
) => {
  const ids: string[] = [];
  for (let cursor = index - 1; cursor >= 0 && ids.length < 2; cursor--) {
    const segment = segments[cursor]!;
    if (segment.type === "attribute") {
      ids.push((segment as AttributeSegment).attributeId);
    } else if (segment.type !== "combine") {
      break;
    }
  }
  return ids;
};

export class DamageRichText extends RichTextDefinition<DamageSegment> {
  readonly type = "damage";
  readonly richTextIds = damageIds;
  readonly schema = damageSchema;

  richTextIdsFor(game: string) {
    return damageIds.filter((id) => (gameOf(id) ?? game) === game);
  }

  override isInvalid(
    segment: DamageSegment,
    index: number,
    segments: readonly SegmentBase[],
    context: RichTextContext,
  ) {
    const restricted = gameOf(segment.richTextId);
    if (restricted !== undefined && restricted !== context.game) {
      return true;
    }
    if (!context.reactions?.richTextIds.includes(segment.richTextId)) {
      return false;
    }
    if (
      context.enabledReactions &&
      !context.enabledReactions.has(segment.richTextId)
    ) {
      return true;
    }
    const elements = precedingAttributeIds(segments, index).flatMap(
      (attributeId) => context.attributeKeys.get(attributeId) ?? [],
    );
    return !context.reactions
      .resolve(elements)
      .some(({ richTextId }) => richTextId === segment.richTextId);
  }
}
