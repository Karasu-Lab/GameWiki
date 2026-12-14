import { z } from "zod";
import { RichTextDefinition } from "./definition";

const percentTypes = {
  "percent-buff": "buff",
  "percent-debuff": "debuff",
} as const;

const percentIds = Object.keys(percentTypes) as [
  keyof typeof percentTypes,
  ...(keyof typeof percentTypes)[],
];

const percentSchema = z
  .object({
    richTextId: z.enum(percentIds),
    value: z
      .string()
      .regex(/^\d+(\.\d+)?$/)
      .transform(Number)
      .pipe(z.number().min(0).max(100000)),
  })
  .transform(({ richTextId, value }) => ({
    type: "percent" as const,
    richTextId,
    percentType: percentTypes[richTextId],
    value,
  }));

export type PercentSegment = z.infer<typeof percentSchema>;

export class PercentRichText extends RichTextDefinition<PercentSegment> {
  readonly type = "percent";
  readonly richTextIds = percentIds;
  readonly schema = percentSchema;
}
