INSERT INTO `games` (`id`, `abbreviation`) VALUES ('honkai-star-rail', 'HSR');
--> statement-breakpoint
INSERT INTO `attributes` (`id`, `game`, `key`, `color`, `icon_url`) VALUES
	(lower(hex(randomblob(12))), 'honkai-star-rail', 'physical', '#C3C8D0', 'https://act-webstatic.hoyoverse.com/event-static-hoyowiki-admin/2024/03/27/43a362875c2955a66ef6cd9236dbf57d_7293610557288342137.png'),
	(lower(hex(randomblob(12))), 'honkai-star-rail', 'fire', '#F4574B', 'https://act-webstatic.hoyoverse.com/event-static-hoyowiki-admin/2024/03/27/ade90b393f1dfffe731766ed98c78746_8365675559481569213.png'),
	(lower(hex(randomblob(12))), 'honkai-star-rail', 'ice', '#4FC4F4', 'https://act-webstatic.hoyoverse.com/event-static-hoyowiki-admin/2024/03/27/e7fda5adc3b8ee20cef753b61ff0ed08_8813940564670780996.png'),
	(lower(hex(randomblob(12))), 'honkai-star-rail', 'lightning', '#C868E8', 'https://act-webstatic.hoyoverse.com/event-static-hoyowiki-admin/2024/03/27/c3bf245ff0e28fab91b126fa8a24917b_5287731351692004917.png'),
	(lower(hex(randomblob(12))), 'honkai-star-rail', 'wind', '#5FD69C', 'https://act-webstatic.hoyoverse.com/event-static-hoyowiki-admin/2024/03/27/8d2992ae95dfe1469af254b923b1129c_5790926101190505253.png'),
	(lower(hex(randomblob(12))), 'honkai-star-rail', 'quantum', '#7A6BF0', 'https://act-webstatic.hoyoverse.com/event-static-hoyowiki-admin/2024/03/27/2d33de43649b480e1d6a9fdb6599b2cb_7381386544905042228.png'),
	(lower(hex(randomblob(12))), 'honkai-star-rail', 'imaginary', '#F2DA4E', 'https://act-webstatic.hoyoverse.com/event-static-hoyowiki-admin/2024/03/27/9ab11de799de29f5c6abbac0a2b305e1_7514369334565575603.png');
--> statement-breakpoint
INSERT INTO `attribute_translations` (`id`, `attribute_id`, `locale`, `name`) VALUES
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'honkai-star-rail' AND `key` = 'physical'), 'ja-jp', '物理'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'honkai-star-rail' AND `key` = 'physical'), 'en-us', 'Physical'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'honkai-star-rail' AND `key` = 'fire'), 'ja-jp', '炎'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'honkai-star-rail' AND `key` = 'fire'), 'en-us', 'Fire'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'honkai-star-rail' AND `key` = 'ice'), 'ja-jp', '氷'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'honkai-star-rail' AND `key` = 'ice'), 'en-us', 'Ice'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'honkai-star-rail' AND `key` = 'lightning'), 'ja-jp', '雷'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'honkai-star-rail' AND `key` = 'lightning'), 'en-us', 'Lightning'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'honkai-star-rail' AND `key` = 'wind'), 'ja-jp', '風'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'honkai-star-rail' AND `key` = 'wind'), 'en-us', 'Wind'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'honkai-star-rail' AND `key` = 'quantum'), 'ja-jp', '量子'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'honkai-star-rail' AND `key` = 'quantum'), 'en-us', 'Quantum'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'honkai-star-rail' AND `key` = 'imaginary'), 'ja-jp', '虚数'),
	(lower(hex(randomblob(12))), (SELECT `id` FROM `attributes` WHERE `game` = 'honkai-star-rail' AND `key` = 'imaginary'), 'en-us', 'Imaginary');
--> statement-breakpoint
CREATE TABLE `honkai_star_rail_character_status` (
	`character_id` text PRIMARY KEY NOT NULL,
	`hp_at_min_level` integer NOT NULL,
	`hp_at_max_level` integer NOT NULL,
	`attack_at_min_level` integer NOT NULL,
	`attack_at_max_level` integer NOT NULL,
	`defense_at_min_level` integer NOT NULL,
	`defense_at_max_level` integer NOT NULL,
	`speed_at_min_level` integer NOT NULL,
	`speed_at_max_level` integer NOT NULL,
	FOREIGN KEY (`character_id`) REFERENCES `characters`(`id`) ON UPDATE no action ON DELETE cascade
);
