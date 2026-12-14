import { z } from "zod";

export const characterLevelRangeSchema = z.object({
  minCharacterLevel: z.number().int().positive(),
  maxCharacterLevel: z.number().int().positive(),
  defaultMaxCharacterLevel: z.number().int().positive(),
  characterLevelCaps: z.array(z.number().int().positive()).min(1),
});

const statValueSchema = z.object({
  atMinLevel: z.number().nonnegative(),
  atMaxLevel: z.number().nonnegative(),
});

export const characterStatusSchema = z.object({
  hp: statValueSchema,
  attack: statValueSchema,
});

export const characterRaritySchema = z.object({
  rarity: z.number().int().positive(),
  color: z.string().regex(/^#[0-9a-fA-F]{6}$/),
});

export const gameSchema = z
  .object({
    id: z.string(),
    abbreviation: z.string().nullable(),
    rarities: z.array(characterRaritySchema).min(1),
  })
  .extend(characterLevelRangeSchema.shape);

export type CharacterStatus = z.infer<typeof characterStatusSchema>;
export type CharacterRarity = z.infer<typeof characterRaritySchema>;
export type CharacterLevelRange = z.infer<typeof characterLevelRangeSchema>;
export type GameResponse = z.infer<typeof gameSchema>;
