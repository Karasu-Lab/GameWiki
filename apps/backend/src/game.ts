import { z } from "zod";
import { richTextSchema } from "./rich_text";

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
  speed: statValueSchema.optional(),
  special: z.record(z.string(), statValueSchema).optional(),
});

export const characterStatusUpdateSchema = z.object({
  hp: statValueSchema.partial().optional(),
  attack: statValueSchema.partial().optional(),
  speed: statValueSchema.partial().optional(),
});

export const statUnitSchema = z.enum(["flat", "percent", "decimal"]);

export const statUnits = {
  hp: "flat",
  attack: "flat",
  defense: "flat",
  speed: "flat",
  "elemental-mastery": "flat",
  "energy-recharge": "percent",
  "crit-rate": "percent",
  "crit-damage": "percent",
  "elemental-damage-bonus": "percent",
  "attribute-damage-bonus": "percent",
  "break-effect": "percent",
  elation: "percent",
  "outgoing-healing": "percent",
  "energy-regeneration-rate": "percent",
  "effect-hit-rate": "percent",
  "effect-resistance": "percent",
  impact: "flat",
  "anomaly-mastery": "flat",
  "anomaly-proficiency": "flat",
  "pen-ratio": "percent",
  pen: "flat",
  "energy-regeneration": "decimal",
} as const satisfies Record<string, z.infer<typeof statUnitSchema>>;

export type StatId = keyof typeof statUnits;

export const statDefinitionSchema = z.object({
  id: z.string(),
  unit: statUnitSchema,
});

export const skillUpdateSchema = z.object({
  name: richTextSchema.optional(),
  description: richTextSchema.optional(),
});

export const specialGaugeUpdateSchema = z.object({
  name: z.string().optional(),
  description: richTextSchema.optional(),
});

export const characterUpdateSchema = z.object({
  name: z.string().trim().min(1).optional(),
  skill: skillUpdateSchema.optional(),
  upperSkill: skillUpdateSchema.optional(),
  specialGauge: specialGaugeUpdateSchema.optional(),
  reactions: z.array(z.string()).optional(),
  thumbnail: z
    .object({
      offsetX: z.number().optional(),
      offsetY: z.number().optional(),
      scale: z.number().positive().optional(),
    })
    .optional(),
  status: characterStatusUpdateSchema.optional(),
});

export const characterRaritySchema = z.object({
  rarity: z.number().int().positive(),
  color: z.string().regex(/^#[0-9a-fA-F]{6}$/),
});

export const skillCategoriesSchema = z.object({
  skill: z.string().nullable(),
  upperSkill: z.string().nullable(),
});

export const gameSchema = z
  .object({
    id: z.string(),
    skillCategories: skillCategoriesSchema,
    stats: z.array(statDefinitionSchema),
    abbreviation: z.string().nullable(),
    rarities: z.array(characterRaritySchema).min(1),
    damageTypes: z.array(z.string()),
    reactionDamageTypes: z.array(z.string()),
  })
  .extend(characterLevelRangeSchema.shape);

export type SpecialGaugeUpdate = z.infer<typeof specialGaugeUpdateSchema>;
export type SkillCategories = z.infer<typeof skillCategoriesSchema>;
export type CharacterStatus = z.infer<typeof characterStatusSchema>;
export type CharacterStatusUpdate = z.infer<typeof characterStatusUpdateSchema>;
export type CharacterUpdate = z.infer<typeof characterUpdateSchema>;
export type CharacterRarity = z.infer<typeof characterRaritySchema>;
export type CharacterLevelRange = z.infer<typeof characterLevelRangeSchema>;
export type GameResponse = z.infer<typeof gameSchema>;
