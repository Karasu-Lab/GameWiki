INSERT INTO `games` (`id`, `abbreviation`) VALUES ('wuthering-waves', 'WW');
--> statement-breakpoint
INSERT INTO `attributes` (`id`, `game`, `key`, `color`, `icon_url`) VALUES
	(lower(hex(randomblob(12))), 'wuthering-waves', 'glacio', '#41AEFB', NULL),
	(lower(hex(randomblob(12))), 'wuthering-waves', 'fusion', '#F0744E', NULL),
	(lower(hex(randomblob(12))), 'wuthering-waves', 'electro', '#B96BFF', NULL),
	(lower(hex(randomblob(12))), 'wuthering-waves', 'aero', '#55FFB5', NULL),
	(lower(hex(randomblob(12))), 'wuthering-waves', 'spectro', '#F8E56C', NULL),
	(lower(hex(randomblob(12))), 'wuthering-waves', 'havoc', '#E649A6', NULL);
