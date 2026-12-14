CREATE TABLE `genshin_impact_character_reactions` (
	`character_id` text NOT NULL,
	`rich_text_id` text NOT NULL,
	PRIMARY KEY(`character_id`, `rich_text_id`),
	FOREIGN KEY (`character_id`) REFERENCES `characters`(`id`) ON UPDATE no action ON DELETE cascade
);
