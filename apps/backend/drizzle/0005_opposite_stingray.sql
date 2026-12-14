ALTER TABLE `character_translations` ADD `element` text;--> statement-breakpoint
ALTER TABLE `character_translations` ADD `weapon_type` text;--> statement-breakpoint
ALTER TABLE `character_translations` ADD `affiliation` text;--> statement-breakpoint
ALTER TABLE `characters` DROP COLUMN `element`;--> statement-breakpoint
ALTER TABLE `characters` DROP COLUMN `weapon_type`;--> statement-breakpoint
ALTER TABLE `characters` DROP COLUMN `affiliation`;