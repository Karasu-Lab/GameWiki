PRAGMA foreign_keys=OFF;--> statement-breakpoint
CREATE TABLE `__new_characters` (
	`id` text PRIMARY KEY NOT NULL,
	`game` text NOT NULL,
	`external_id` text NOT NULL,
	`name` text NOT NULL,
	`element` text,
	`weapon_type` text,
	`affiliation` text,
	`rarity` integer,
	`icon_url` text,
	`created_at` integer DEFAULT (unixepoch()) NOT NULL
);
--> statement-breakpoint
INSERT INTO `__new_characters`("id", "game", "external_id", "name", "element", "weapon_type", "affiliation", "rarity", "icon_url", "created_at") SELECT "id", "game", "external_id", "name", "element", "weapon_type", "affiliation", "rarity", "icon_url", "created_at" FROM `characters`;--> statement-breakpoint
DROP TABLE `characters`;--> statement-breakpoint
ALTER TABLE `__new_characters` RENAME TO `characters`;--> statement-breakpoint
PRAGMA foreign_keys=ON;--> statement-breakpoint
CREATE UNIQUE INDEX `characters_game_external_id_idx` ON `characters` (`game`,`external_id`);--> statement-breakpoint
CREATE INDEX `characters_game_name_idx` ON `characters` (`game`,`name`);