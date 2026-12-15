import { z } from "zod";
import { RichTextDefinition } from "./definition";

const gaugeSchema = z
  .object({
    richTextId: z.literal("gauge"),
    value: z.literal("special"),
  })
  .transform(({ richTextId }) => ({
    type: "gauge" as const,
    richTextId,
  }));

export type GaugeSegment = z.infer<typeof gaugeSchema>;

export class GaugeRichText extends RichTextDefinition<GaugeSegment> {
  readonly type = "gauge";
  readonly richTextIds = ["gauge"];
  readonly schema = gaugeSchema;
}
