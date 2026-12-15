import { z } from "zod";
import {
  RichTextDefinition,
  type RichTextContext,
  type SegmentBase,
} from "./definition";

const statSchema = z
  .object({
    richTextId: z.literal("stat"),
    value: z.string().regex(/^[a-z0-9]+(-[a-z0-9]+)*$/),
  })
  .transform(({ richTextId, value }) => ({
    type: "stat" as const,
    richTextId,
    statId: value,
  }));

export type StatSegment = z.infer<typeof statSchema>;

export class StatRichText extends RichTextDefinition<StatSegment> {
  readonly type = "stat";
  readonly richTextIds = ["stat"];
  readonly schema = statSchema;

  override isInvalid(
    segment: StatSegment,
    _index: number,
    _segments: readonly SegmentBase[],
    context: RichTextContext,
  ) {
    return !context.stats?.has(segment.statId);
  }
}
