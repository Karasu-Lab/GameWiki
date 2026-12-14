import { z } from "zod";

export const gameSchema = z.object({
  id: z.string(),
  abbreviation: z.string().nullable(),
});

export type GameResponse = z.infer<typeof gameSchema>;
