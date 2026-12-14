CREATE TABLE `genshin_impact_character_status` (
	`character_id` text PRIMARY KEY NOT NULL,
	`hp_at_min_level` integer NOT NULL,
	`hp_at_max_level` integer NOT NULL,
	`attack_at_min_level` integer NOT NULL,
	`attack_at_max_level` integer NOT NULL,
	`defense_at_min_level` integer NOT NULL,
	`defense_at_max_level` integer NOT NULL,
	`ascension_stat` text NOT NULL,
	`ascension_stat_at_max_level` real NOT NULL,
	FOREIGN KEY (`character_id`) REFERENCES `characters`(`id`) ON UPDATE no action ON DELETE cascade
);
