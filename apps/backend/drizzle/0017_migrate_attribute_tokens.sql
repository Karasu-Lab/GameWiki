UPDATE `characters` SET
	`skill_name` = REPLACE(REPLACE(`skill_name`, '<:genshin-impact-:', '<:attribute-:'), '<:wuthering-waves-:', '<:attribute-:'),
	`skill_description` = REPLACE(REPLACE(`skill_description`, '<:genshin-impact-:', '<:attribute-:'), '<:wuthering-waves-:', '<:attribute-:'),
	`upper_skill_name` = REPLACE(REPLACE(`upper_skill_name`, '<:genshin-impact-:', '<:attribute-:'), '<:wuthering-waves-:', '<:attribute-:'),
	`upper_skill_description` = REPLACE(REPLACE(`upper_skill_description`, '<:genshin-impact-:', '<:attribute-:'), '<:wuthering-waves-:', '<:attribute-:');
