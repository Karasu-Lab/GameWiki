import { z } from "zod";
import { urlSchema } from "./url";

export const attributeSchema = z.object({
  id: z.string(),
  color: z.string().regex(/^#[0-9A-Fa-f]{6}$/),
  iconUrl: urlSchema.nullable(),
});

export type AttributeResponse = z.infer<typeof attributeSchema>;
