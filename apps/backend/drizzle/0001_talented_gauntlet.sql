CREATE TABLE `character_translations` (
	`id` integer PRIMARY KEY AUTOINCREMENT NOT NULL,
	`game` text NOT NULL,
	`external_id` text NOT NULL,
	`locale` text NOT NULL,
	`name` text NOT NULL
);
--> statement-breakpoint
CREATE UNIQUE INDEX `character_translations_character_locale_idx` ON `character_translations` (`game`,`external_id`,`locale`);--> statement-breakpoint
CREATE INDEX `character_translations_name_idx` ON `character_translations` (`name`);