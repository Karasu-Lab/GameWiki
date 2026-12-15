CREATE TABLE `special_gauges` (
	`id` text PRIMARY KEY NOT NULL,
	`character_id` text NOT NULL,
	`name` text,
	FOREIGN KEY (`character_id`) REFERENCES `characters`(`id`) ON UPDATE no action ON DELETE cascade
);
--> statement-breakpoint
CREATE UNIQUE INDEX `special_gauges_character_id_unique` ON `special_gauges` (`character_id`);
--> statement-breakpoint
CREATE TABLE `special_gauge_descriptions` (
	`gauge_id` text PRIMARY KEY NOT NULL,
	`description` text NOT NULL,
	FOREIGN KEY (`gauge_id`) REFERENCES `special_gauges`(`id`) ON UPDATE no action ON DELETE cascade
);
