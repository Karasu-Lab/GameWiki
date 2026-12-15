import { z } from "zod";
import { RichTextDefinition } from "./definition";

const characterNameSchema = z
  .object({
    richTextId: z.literal("character"),
    value: z.literal("name"),
  })
  .transform(({ richTextId }) => ({
    type: "character" as const,
    richTextId,
  }));

export type CharacterNameSegment = z.infer<typeof characterNameSchema>;

export class CharacterNameRichText extends RichTextDefinition<CharacterNameSegment> {
  readonly type = "character";
  readonly richTextIds = ["character"];
  readonly schema = characterNameSchema;
}
