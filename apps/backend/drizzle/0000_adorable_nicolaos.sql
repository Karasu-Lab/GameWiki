CREATE TABLE `characters` (
	`id` integer PRIMARY KEY AUTOINCREMENT NOT NULL,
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
CREATE UNIQUE INDEX `characters_game_external_id_idx` ON `characters` (`game`,`external_id`);--> statement-breakpoint
CREATE INDEX `characters_game_name_idx` ON `characters` (`game`,`name`);