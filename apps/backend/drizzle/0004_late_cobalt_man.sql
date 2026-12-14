DROP INDEX `characters_game_name_idx`;--> statement-breakpoint
ALTER TABLE `characters` DROP COLUMN `name`;--> statement-breakpoint
DROP TABLE `character_translations`;--> statement-breakpoint
CREATE TABLE `character_translations` (
	`id` text PRIMARY KEY NOT NULL,
	`character_id` text NOT NULL,
	`locale` text NOT NULL,
	`name` text NOT NULL,
	FOREIGN KEY (`character_id`) REFERENCES `characters`(`id`) ON UPDATE no action ON DELETE cascade
);
--> statement-breakpoint
CREATE UNIQUE INDEX `character_translations_character_locale_idx` ON `character_translations` (`character_id`,`locale`);--> statement-breakpoint
CREATE INDEX `character_translations_name_idx` ON `character_translations` (`name`);
