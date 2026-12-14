import { z } from "zod";
import { RichTextDefinition, type RichTextContext } from "./definition";

const attributeSchema = z
  .object({
    richTextId: z.literal("attribute"),
    value: z.string().regex(/^[a-z0-9]+$/),
  })
  .transform(({ richTextId, value }) => ({
    type: "attribute" as const,
    richTextId,
    attributeId: value,
  }));

export type AttributeSegment = z.infer<typeof attributeSchema>;

export class AttributeRichText extends RichTextDefinition<AttributeSegment> {
  readonly type = "attribute";
  readonly richTextIds = ["attribute"];
  readonly schema = attributeSchema;

  override isInvalid(
    segment: AttributeSegment,
    _index: number,
    _segments: readonly unknown[],
    context: RichTextContext,
  ) {
    return !context.attributeKeys.has(segment.attributeId);
  }
}
