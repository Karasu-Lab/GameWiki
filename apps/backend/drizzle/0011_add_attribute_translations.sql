CREATE TABLE `attribute_translations` (
	`id` text PRIMARY KEY NOT NULL,
	`attribute_id` text NOT NULL,
	`locale` text NOT NULL,
	`name` text NOT NULL,
	FOREIGN KEY (`attribute_id`) REFERENCES `attributes`(`id`) ON UPDATE no action ON DELETE cascade
);
--> statement-breakpoint
CREATE UNIQUE INDEX `attribute_translations_attribute_locale_idx` ON `attribute_translations` (`attribute_id`,`locale`);
--> statement-breakpoint
INSERT INTO `attribute_translations` (`id`, `attribute_id`, `locale`, `name`) VALUES
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'genshin-impact' AND `key` = 'pyro'), 'ja-jp', '炎'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'genshin-impact' AND `key` = 'pyro'), 'en-us', 'Pyro'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'genshin-impact' AND `key` = 'hydro'), 'ja-jp', '水'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'genshin-impact' AND `key` = 'hydro'), 'en-us', 'Hydro'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'genshin-impact' AND `key` = 'dendro'), 'ja-jp', '草'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'genshin-impact' AND `key` = 'dendro'), 'en-us', 'Dendro'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'genshin-impact' AND `key` = 'electro'), 'ja-jp', '雷'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'genshin-impact' AND `key` = 'electro'), 'en-us', 'Electro'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'genshin-impact' AND `key` = 'anemo'), 'ja-jp', '風'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'genshin-impact' AND `key` = 'anemo'), 'en-us', 'Anemo'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'genshin-impact' AND `key` = 'cryo'), 'ja-jp', '氷'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'genshin-impact' AND `key` = 'cryo'), 'en-us', 'Cryo'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'genshin-impact' AND `key` = 'geo'), 'ja-jp', '岩'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'genshin-impact' AND `key` = 'geo'), 'en-us', 'Geo'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'wuthering-waves' AND `key` = 'glacio'), 'ja-jp', '凝縮'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'wuthering-waves' AND `key` = 'glacio'), 'en-us', 'Glacio'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'wuthering-waves' AND `key` = 'fusion'), 'ja-jp', '焦熱'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'wuthering-waves' AND `key` = 'fusion'), 'en-us', 'Fusion'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'wuthering-waves' AND `key` = 'electro'), 'ja-jp', '電導'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'wuthering-waves' AND `key` = 'electro'), 'en-us', 'Electro'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'wuthering-waves' AND `key` = 'aero'), 'ja-jp', '気動'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'wuthering-waves' AND `key` = 'aero'), 'en-us', 'Aero'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'wuthering-waves' AND `key` = 'spectro'), 'ja-jp', '回折'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'wuthering-waves' AND `key` = 'spectro'), 'en-us', 'Spectro'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'wuthering-waves' AND `key` = 'havoc'), 'ja-jp', '消滅'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'wuthering-waves' AND `key` = 'havoc'), 'en-us', 'Havoc');
