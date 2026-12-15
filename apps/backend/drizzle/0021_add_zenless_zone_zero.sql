INSERT INTO `games` (`id`, `abbreviation`) VALUES ('zenless-zone-zero', 'ZZZ');
--> statement-breakpoint
INSERT INTO `attributes` (`id`, `game`, `key`, `color`, `icon_url`) VALUES
	(lower(hex(randomblob(12))), 'zenless-zone-zero', 'physical', '#F5C330', 'https://act-webstatic.hoyoverse.com/event-static-hoyowiki-admin/2024/05/07/b34f33a07ddfae7bbd014a5e36443ea4_127526883819084638.png'),
	(lower(hex(randomblob(12))), 'zenless-zone-zero', 'fire', '#FF5A2C', 'https://act-webstatic.hoyoverse.com/event-static-hoyowiki-admin/2024/05/07/f7bdcd7c6574c22e6c90f25cae025376_3782022421620830515.png'),
	(lower(hex(randomblob(12))), 'zenless-zone-zero', 'ice', '#98EFF0', 'https://act-webstatic.hoyoverse.com/event-static-hoyowiki-admin/2024/05/07/a99ef1d28678ab2e82b25099416e2802_8886922862138996075.png'),
	(lower(hex(randomblob(12))), 'zenless-zone-zero', 'electric', '#2EB6FF', 'https://act-webstatic.hoyoverse.com/event-static-hoyowiki-admin/2024/05/07/23f0846bd60219d09ab419b831ce2de7_2106359761671844521.png'),
	(lower(hex(randomblob(12))), 'zenless-zone-zero', 'ether', '#FE437E', 'https://act-webstatic.hoyoverse.com/event-static-hoyowiki-admin/2024/05/07/4b33b2be46b732ab987c6b12903bc8c4_6165206938504838110.png'),
	(lower(hex(randomblob(12))), 'zenless-zone-zero', 'wind', '#5BDB9A', 'https://act-webstatic.hoyoverse.com/event-static-hoyowiki-admin/2026/05/07/ca1380b043acf79edd88488daa8f684f_9103230267957946619.png'),
	(lower(hex(randomblob(12))), 'zenless-zone-zero', 'frost', '#6FC8FF', 'https://act-webstatic.hoyoverse.com/event-static-hoyowiki-admin/2024/12/16/0f1f7248fb12dcc6dcd53bd5317de36a_1299839726293114756.png'),
	(lower(hex(randomblob(12))), 'zenless-zone-zero', 'auric-ink', '#D9B45B', 'https://act-webstatic.hoyoverse.com/event-static-hoyowiki-admin/2025/05/28/6f078ae60e8befb6c81a1940b2d2f23e_7885190983294402190.png'),
	(lower(hex(randomblob(12))), 'zenless-zone-zero', 'honed-edge', '#B8C4D6', 'https://act-webstatic.hoyoverse.com/event-static-hoyowiki-admin/2025/12/19/829a5c02fb05e9e2b62fa85948ce2622_6316062390428861082.png'),
	(lower(hex(randomblob(12))), 'zenless-zone-zero', 'lumiflux', '#FFF3B0', 'https://act-webstatic.hoyoverse.com/event-static-hoyowiki-admin/2026/07/23/3434f5b56f2731a96cac79a625037150_8140029120562329519.png');
--> statement-breakpoint
CREATE TABLE `zenless_zone_zero_character_status` (
	`character_id` text PRIMARY KEY NOT NULL,
	`hp_at_min_level` integer NOT NULL,
	`hp_at_max_level` integer NOT NULL,
	`attack_at_min_level` integer NOT NULL,
	`attack_at_max_level` integer NOT NULL,
	`defense_at_min_level` integer NOT NULL,
	`defense_at_max_level` integer NOT NULL,
	FOREIGN KEY (`character_id`) REFERENCES `characters`(`id`) ON UPDATE no action ON DELETE cascade
);
