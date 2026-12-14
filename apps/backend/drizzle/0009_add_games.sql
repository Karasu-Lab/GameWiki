CREATE TABLE `games` (
	`id` text PRIMARY KEY NOT NULL,
	`abbreviation` text
);
--> statement-breakpoint
INSERT INTO `games` (`id`, `abbreviation`) VALUES ('genshin-impact', 'GI');
