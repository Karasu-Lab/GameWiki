import { z } from "zod";
import { RichTextDefinition } from "./definition";

const operators = ["plus"] as const;

const combineSchema = z
  .object({
    richTextId: z.literal("combine"),
    value: z.enum(operators),
  })
  .transform(({ richTextId, value }) => ({
    type: "combine" as const,
    richTextId,
    operator: value,
  }));

export type CombineSegment = z.infer<typeof combineSchema>;

export class CombineRichText extends RichTextDefinition<CombineSegment> {
  readonly type = "combine";
  readonly richTextIds = ["combine"];
  readonly schema = combineSchema;
}
