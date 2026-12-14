ALTER TABLE `characters` ADD `element` text;--> statement-breakpoint
ALTER TABLE `characters` ADD `weapon_type` text;--> statement-breakpoint
ALTER TABLE `characters` ADD `affiliation` text;--> statement-breakpoint
ALTER TABLE `character_translations` DROP COLUMN `element`;--> statement-breakpoint
ALTER TABLE `character_translations` DROP COLUMN `weapon_type`;--> statement-breakpoint
ALTER TABLE `character_translations` DROP COLUMN `affiliation`;