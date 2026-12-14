ALTER TABLE `characters` RENAME COLUMN `skill` TO `skill_description`;
--> statement-breakpoint
ALTER TABLE `characters` RENAME COLUMN `upper_skill` TO `upper_skill_description`;
--> statement-breakpoint
ALTER TABLE `characters` ADD `skill_name` text;
--> statement-breakpoint
ALTER TABLE `characters` ADD `upper_skill_name` text;
