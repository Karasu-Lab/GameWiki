import { z, ZodError } from "zod";
import { AttributeRichText, type AttributeSegment } from "./attribute";
import {
  CharacterNameRichText,
  type CharacterNameSegment,
} from "./character_name";
import { CombineRichText, type CombineSegment } from "./combine";
import { GaugeRichText, type GaugeSegment } from "./gauge";
import { DamageRichText, type DamageSegment } from "./damage";
import type { RichTextContext } from "./definition";
import { PercentRichText, type PercentSegment } from "./percent";
import { StatRichText, type StatSegment } from "./stat";

const attribute = new AttributeRichText();
const combine = new CombineRichText();
const percent = new PercentRichText();
const damage = new DamageRichText();
const stat = new StatRichText();
const gauge = new GaugeRichText();
const characterName = new CharacterNameRichText();

const definitions = [
  attribute,
  combine,
  percent,
  damage,
  stat,
  gauge,
  characterName,
] as const;

const richTextIds = definitions
  .flatMap(({ richTextIds }) => [...richTextIds])
  .sort((a, b) => b.length - a.length);

const tokenPattern = new RegExp(
  `^<(${richTextIds.join("|")})-([a-z0-9.,-]*)>$`,
);

const tokenCandidatePattern = new RegExp(
  `<(?:${richTextIds.join("|")})-[^>]*>`,
  "g",
);

export const richTextTokenSchema = z
  .string()
  .regex(tokenPattern)
  .transform((token) => {
    const [, richTextId = "", value = ""] = token.match(tokenPattern)!;
    return { richTextId, value };
  })
  .pipe(
    z.union([
      attribute.schema,
      combine.schema,
      percent.schema,
      damage.schema,
      stat.schema,
      gauge.schema,
      characterName.schema,
    ]),
  );

export type RichTextToken =
  | AttributeSegment
  | CombineSegment
  | PercentSegment
  | DamageSegment
  | StatSegment
  | GaugeSegment
  | CharacterNameSegment;

export type RichTextSegment = { type: "text"; text: string } | RichTextToken;

export const parseRichText = (text: string): RichTextSegment[] => {
  const segments: RichTextSegment[] = [];
  let cursor = 0;
  for (const match of text.matchAll(tokenCandidatePattern)) {
    if (match.index > cursor) {
      segments.push({ type: "text", text: text.slice(cursor, match.index) });
    }
    segments.push(richTextTokenSchema.parse(match[0]));
    cursor = match.index + match[0].length;
  }
  if (cursor < text.length) {
    segments.push({ type: "text", text: text.slice(cursor) });
  }
  return segments;
};

export const richTextSchema = z.string().superRefine((text, context) => {
  try {
    parseRichText(text);
  } catch (error) {
    if (error instanceof ZodError) {
      context.addIssue({
        code: "custom",
        message: "Invalid rich text token. Expected <richTextId-value>",
      });
      return;
    }
    throw error;
  }
});

export const isRichTextInvalid = (
  segments: readonly RichTextSegment[],
  context: RichTextContext,
) =>
  segments.some((segment, index) => {
    const definition = definitions.find(({ type }) => type === segment.type);
    return (
      definition?.isInvalid(segment as never, index, segments, context) ?? false
    );
  });

export const damageRichTextIdsFor = (game: string) =>
  damage.richTextIdsFor(game);
