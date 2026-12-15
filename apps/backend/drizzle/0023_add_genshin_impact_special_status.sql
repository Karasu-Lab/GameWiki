ALTER TABLE `genshin_impact_character_status` ADD `elemental_mastery_at_min_level` real DEFAULT 0 NOT NULL;
--> statement-breakpoint
ALTER TABLE `genshin_impact_character_status` ADD `elemental_mastery_at_max_level` real DEFAULT 0 NOT NULL;
--> statement-breakpoint
ALTER TABLE `genshin_impact_character_status` ADD `energy_recharge_at_min_level` real DEFAULT 100 NOT NULL;
--> statement-breakpoint
ALTER TABLE `genshin_impact_character_status` ADD `energy_recharge_at_max_level` real DEFAULT 100 NOT NULL;
--> statement-breakpoint
ALTER TABLE `genshin_impact_character_status` ADD `crit_rate_at_min_level` real DEFAULT 5 NOT NULL;
--> statement-breakpoint
ALTER TABLE `genshin_impact_character_status` ADD `crit_rate_at_max_level` real DEFAULT 5 NOT NULL;
--> statement-breakpoint
ALTER TABLE `genshin_impact_character_status` ADD `crit_damage_at_min_level` real DEFAULT 50 NOT NULL;
--> statement-breakpoint
ALTER TABLE `genshin_impact_character_status` ADD `crit_damage_at_max_level` real DEFAULT 50 NOT NULL;
--> statement-breakpoint
ALTER TABLE `genshin_impact_character_status` ADD `elemental_damage_bonus_at_min_level` real DEFAULT 0 NOT NULL;
--> statement-breakpoint
ALTER TABLE `genshin_impact_character_status` ADD `elemental_damage_bonus_at_max_level` real DEFAULT 0 NOT NULL;
