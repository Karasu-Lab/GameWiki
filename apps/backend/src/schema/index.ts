import { createId } from "@paralleldrive/cuid2";
import { sql } from "drizzle-orm";
import {
  index,
  integer,
  primaryKey,
  real,
  sqliteTable,
  text,
  uniqueIndex,
} from "drizzle-orm/sqlite-core";

export const games = sqliteTable("games", {
  id: text("id").primaryKey(),
  abbreviation: text("abbreviation"),
});

export const attributes = sqliteTable(
  "attributes",
  {
    id: text("id")
      .primaryKey()
      .$defaultFn(() => createId()),
    game: text("game").notNull(),
    key: text("key").notNull(),
    color: text("color").notNull(),
    iconUrl: text("icon_url"),
  },
  (table) => [uniqueIndex("attributes_game_key_idx").on(table.game, table.key)],
);

export const attributeTranslations = sqliteTable(
  "attribute_translations",
  {
    id: text("id")
      .primaryKey()
      .$defaultFn(() => createId()),
    attributeId: text("attribute_id")
      .notNull()
      .references(() => attributes.id, { onDelete: "cascade" }),
    locale: text("locale").notNull(),
    name: text("name").notNull(),
  },
  (table) => [
    uniqueIndex("attribute_translations_attribute_locale_idx").on(
      table.attributeId,
      table.locale,
    ),
  ],
);

export const characters = sqliteTable(
  "characters",
  {
    id: text("id")
      .primaryKey()
      .$defaultFn(() => createId()),
    game: text("game").notNull(),
    externalId: text("external_id").notNull(),
    attributeId: text("attribute_id").references(() => attributes.id),
    weaponType: text("weapon_type"),
    affiliation: text("affiliation"),
    rarity: integer("rarity"),
    iconUrl: text("icon_url"),
    thumbnailUrl: text("thumbnail_url"),
    skillName: text("skill_name"),
    skillDescription: text("skill_description"),
    upperSkillName: text("upper_skill_name"),
    upperSkillDescription: text("upper_skill_description"),
    thumbnailOffsetX: real("thumbnail_offset_x").notNull().default(0),
    thumbnailOffsetY: real("thumbnail_offset_y").notNull().default(0),
    thumbnailScale: real("thumbnail_scale").notNull().default(1),
    createdAt: integer("created_at", { mode: "timestamp" })
      .notNull()
      .default(sql`(unixepoch())`),
  },
  (table) => [
    uniqueIndex("characters_game_external_id_idx").on(
      table.game,
      table.externalId,
    ),
  ],
);

export const characterTranslations = sqliteTable(
  "character_translations",
  {
    id: text("id")
      .primaryKey()
      .$defaultFn(() => createId()),
    characterId: text("character_id")
      .notNull()
      .references(() => characters.id, { onDelete: "cascade" }),
    locale: text("locale").notNull(),
    name: text("name").notNull(),
  },
  (table) => [
    uniqueIndex("character_translations_character_locale_idx").on(
      table.characterId,
      table.locale,
    ),
    index("character_translations_name_idx").on(table.name),
  ],
);

export const images = sqliteTable(
  "images",
  {
    id: text("id")
      .primaryKey()
      .$defaultFn(() => createId()),
    characterId: text("character_id")
      .notNull()
      .references(() => characters.id, { onDelete: "cascade" }),
    kind: text("kind", { enum: ["icon", "thumbnail"] }).notNull(),
    sourceUrl: text("source_url").notNull(),
    hash: text("hash").notNull(),
    contentType: text("content_type").notNull(),
    size: integer("size").notNull(),
    createdAt: integer("created_at", { mode: "timestamp" })
      .notNull()
      .default(sql`(unixepoch())`),
  },
  (table) => [
    uniqueIndex("images_character_kind_idx").on(table.characterId, table.kind),
    index("images_hash_idx").on(table.hash),
  ],
);

export const genshinImpactCharacterStatus = sqliteTable(
  "genshin_impact_character_status",
  {
    characterId: text("character_id")
      .primaryKey()
      .references(() => characters.id, { onDelete: "cascade" }),
    hpAtMinLevel: integer("hp_at_min_level").notNull(),
    hpAtMaxLevel: integer("hp_at_max_level").notNull(),
    attackAtMinLevel: integer("attack_at_min_level").notNull(),
    attackAtMaxLevel: integer("attack_at_max_level").notNull(),
    defenseAtMinLevel: integer("defense_at_min_level").notNull(),
    defenseAtMaxLevel: integer("defense_at_max_level").notNull(),
    ascensionStat: text("ascension_stat").notNull(),
    ascensionStatAtMaxLevel: real("ascension_stat_at_max_level").notNull(),
    elementalMasteryAtMinLevel: real("elemental_mastery_at_min_level")
      .notNull()
      .default(0),
    elementalMasteryAtMaxLevel: real("elemental_mastery_at_max_level")
      .notNull()
      .default(0),
    energyRechargeAtMinLevel: real("energy_recharge_at_min_level")
      .notNull()
      .default(100),
    energyRechargeAtMaxLevel: real("energy_recharge_at_max_level")
      .notNull()
      .default(100),
    critRateAtMinLevel: real("crit_rate_at_min_level").notNull().default(5),
    critRateAtMaxLevel: real("crit_rate_at_max_level").notNull().default(5),
    critDamageAtMinLevel: real("crit_damage_at_min_level")
      .notNull()
      .default(50),
    critDamageAtMaxLevel: real("crit_damage_at_max_level")
      .notNull()
      .default(50),
    elementalDamageBonusAtMinLevel: real("elemental_damage_bonus_at_min_level")
      .notNull()
      .default(0),
    elementalDamageBonusAtMaxLevel: real("elemental_damage_bonus_at_max_level")
      .notNull()
      .default(0),
  },
);

export const honkaiStarRailCharacterStatus = sqliteTable(
  "honkai_star_rail_character_status",
  {
    characterId: text("character_id")
      .primaryKey()
      .references(() => characters.id, { onDelete: "cascade" }),
    hpAtMinLevel: integer("hp_at_min_level").notNull(),
    hpAtMaxLevel: integer("hp_at_max_level").notNull(),
    attackAtMinLevel: integer("attack_at_min_level").notNull(),
    attackAtMaxLevel: integer("attack_at_max_level").notNull(),
    defenseAtMinLevel: integer("defense_at_min_level").notNull(),
    defenseAtMaxLevel: integer("defense_at_max_level").notNull(),
    speedAtMinLevel: integer("speed_at_min_level").notNull(),
    speedAtMaxLevel: integer("speed_at_max_level").notNull(),
    critRateAtMinLevel: real("crit_rate_at_min_level").notNull().default(5),
    critRateAtMaxLevel: real("crit_rate_at_max_level").notNull().default(5),
    critDamageAtMinLevel: real("crit_damage_at_min_level")
      .notNull()
      .default(50),
    critDamageAtMaxLevel: real("crit_damage_at_max_level")
      .notNull()
      .default(50),
    attributeDamageBonusAtMinLevel: real("attribute_damage_bonus_at_min_level")
      .notNull()
      .default(0),
    attributeDamageBonusAtMaxLevel: real("attribute_damage_bonus_at_max_level")
      .notNull()
      .default(0),
    breakEffectAtMinLevel: real("break_effect_at_min_level")
      .notNull()
      .default(0),
    breakEffectAtMaxLevel: real("break_effect_at_max_level")
      .notNull()
      .default(0),
    elationAtMinLevel: real("elation_at_min_level").notNull().default(0),
    elationAtMaxLevel: real("elation_at_max_level").notNull().default(0),
    outgoingHealingAtMinLevel: real("outgoing_healing_at_min_level")
      .notNull()
      .default(0),
    outgoingHealingAtMaxLevel: real("outgoing_healing_at_max_level")
      .notNull()
      .default(0),
    energyRegenerationRateAtMinLevel: real(
      "energy_regeneration_rate_at_min_level",
    )
      .notNull()
      .default(100),
    energyRegenerationRateAtMaxLevel: real(
      "energy_regeneration_rate_at_max_level",
    )
      .notNull()
      .default(100),
    effectHitRateAtMinLevel: real("effect_hit_rate_at_min_level")
      .notNull()
      .default(0),
    effectHitRateAtMaxLevel: real("effect_hit_rate_at_max_level")
      .notNull()
      .default(0),
    effectResistanceAtMinLevel: real("effect_resistance_at_min_level")
      .notNull()
      .default(0),
    effectResistanceAtMaxLevel: real("effect_resistance_at_max_level")
      .notNull()
      .default(0),
  },
);

export const zenlessZoneZeroCharacterStatus = sqliteTable(
  "zenless_zone_zero_character_status",
  {
    critRateAtMinLevel: real("crit_rate_at_min_level").notNull().default(5),
    critRateAtMaxLevel: real("crit_rate_at_max_level").notNull().default(5),
    critDamageAtMinLevel: real("crit_damage_at_min_level")
      .notNull()
      .default(50),
    critDamageAtMaxLevel: real("crit_damage_at_max_level")
      .notNull()
      .default(50),
    impactAtMinLevel: real("impact_at_min_level").notNull().default(0),
    impactAtMaxLevel: real("impact_at_max_level").notNull().default(0),
    anomalyMasteryAtMinLevel: real("anomaly_mastery_at_min_level")
      .notNull()
      .default(0),
    anomalyMasteryAtMaxLevel: real("anomaly_mastery_at_max_level")
      .notNull()
      .default(0),
    anomalyProficiencyAtMinLevel: real("anomaly_proficiency_at_min_level")
      .notNull()
      .default(0),
    anomalyProficiencyAtMaxLevel: real("anomaly_proficiency_at_max_level")
      .notNull()
      .default(0),
    penRatioAtMinLevel: real("pen_ratio_at_min_level").notNull().default(0),
    penRatioAtMaxLevel: real("pen_ratio_at_max_level").notNull().default(0),
    penAtMinLevel: real("pen_at_min_level").notNull().default(0),
    penAtMaxLevel: real("pen_at_max_level").notNull().default(0),
    energyRegenerationAtMinLevel: real("energy_regeneration_at_min_level")
      .notNull()
      .default(0),
    energyRegenerationAtMaxLevel: real("energy_regeneration_at_max_level")
      .notNull()
      .default(0),
    attributeDamageBonusAtMinLevel: real("attribute_damage_bonus_at_min_level")
      .notNull()
      .default(0),
    attributeDamageBonusAtMaxLevel: real("attribute_damage_bonus_at_max_level")
      .notNull()
      .default(0),
    characterId: text("character_id")
      .primaryKey()
      .references(() => characters.id, { onDelete: "cascade" }),
    hpAtMinLevel: integer("hp_at_min_level").notNull(),
    hpAtMaxLevel: integer("hp_at_max_level").notNull(),
    attackAtMinLevel: integer("attack_at_min_level").notNull(),
    attackAtMaxLevel: integer("attack_at_max_level").notNull(),
    defenseAtMinLevel: integer("defense_at_min_level").notNull(),
    defenseAtMaxLevel: integer("defense_at_max_level").notNull(),
  },
);

export const genshinImpactCharacterReactions = sqliteTable(
  "genshin_impact_character_reactions",
  {
    characterId: text("character_id")
      .notNull()
      .references(() => characters.id, { onDelete: "cascade" }),
    richTextId: text("rich_text_id").notNull(),
  },
  (table) => [primaryKey({ columns: [table.characterId, table.richTextId] })],
);

export const specialGauges = sqliteTable("special_gauges", {
  id: text("id")
    .primaryKey()
    .$defaultFn(() => createId()),
  characterId: text("character_id")
    .notNull()
    .unique()
    .references(() => characters.id, { onDelete: "cascade" }),
  name: text("name"),
});

export const specialGaugeDescriptions = sqliteTable(
  "special_gauge_descriptions",
  {
    gaugeId: text("gauge_id")
      .primaryKey()
      .references(() => specialGauges.id, { onDelete: "cascade" }),
    description: text("description").notNull(),
  },
);

export type ImageKind = (typeof images.kind.enumValues)[number];
export type NewImage = typeof images.$inferInsert;
export type Attribute = typeof attributes.$inferSelect;
export type Character = typeof characters.$inferSelect;
export type NewCharacter = typeof characters.$inferInsert;
export type NewCharacterTranslation = typeof characterTranslations.$inferInsert;
