CREATE TABLE `attributes` (
	`id` text PRIMARY KEY NOT NULL,
	`game` text NOT NULL,
	`key` text NOT NULL,
	`color` text NOT NULL,
	`icon_url` text
);
--> statement-breakpoint
CREATE UNIQUE INDEX `attributes_game_key_idx` ON `attributes` (`game`,`key`);
--> statement-breakpoint
INSERT INTO `attributes` (`id`, `game`, `key`, `color`, `icon_url`) VALUES
	(lower(hex(randomblob(12))), 'genshin-impact', 'pyro', '#FF6A3D', 'https://act-webstatic.hoyoverse.com/event-static-hoyowiki-admin/2024/03/27/ac3123b42bf631685287e76c8c834a6c_564491877314389852.png'),
	(lower(hex(randomblob(12))), 'genshin-impact', 'hydro', '#33A8FF', 'https://act-webstatic.hoyoverse.com/event-static-hoyowiki-admin/2024/03/27/f54c8f0dae23fced358c28126f220a11_8997562060019157249.png'),
	(lower(hex(randomblob(12))), 'genshin-impact', 'dendro', '#A5C83B', 'https://act-webstatic.hoyoverse.com/event-static-hoyowiki-admin/2024/03/27/bda7c6cf71ea059c6abc086405a7cdd5_1717146848708050949.png'),
	(lower(hex(randomblob(12))), 'genshin-impact', 'electro', '#B15EFF', 'https://act-webstatic.hoyoverse.com/event-static-hoyowiki-admin/2024/03/27/16d344b6abbc369a2db9d46d6f31305b_7144738962629629573.png'),
	(lower(hex(randomblob(12))), 'genshin-impact', 'anemo', '#4FD6B0', 'https://act-webstatic.hoyoverse.com/event-static-hoyowiki-admin/2024/03/27/6b5c0d861fd1b4791bd602d3e7296598_8700657350379813969.png'),
	(lower(hex(randomblob(12))), 'genshin-impact', 'cryo', '#9FE6FF', 'https://act-webstatic.hoyoverse.com/event-static-hoyowiki-admin/2024/03/27/157c22f5fd473d3c1684c6ee981540b6_1601711336893201442.png'),
	(lower(hex(randomblob(12))), 'genshin-impact', 'geo', '#F5B72E', 'https://act-webstatic.hoyoverse.com/event-static-hoyowiki-admin/2024/03/27/9c4cd6e14b87fc262cca36e6d0e9bdb0_1526899214861833594.png');
--> statement-breakpoint
ALTER TABLE `characters` ADD `attribute_id` text REFERENCES attributes(id);
--> statement-breakpoint
UPDATE `characters` SET `attribute_id` = (SELECT `id` FROM `attributes` WHERE `attributes`.`game` = `characters`.`game` AND `attributes`.`key` = `characters`.`element`);
--> statement-breakpoint
ALTER TABLE `characters` DROP COLUMN `element`;
