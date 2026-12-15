UPDATE `characters` SET
	`skill_name` = REPLACE(`skill_name`, '<:attribute-:', '<attribute-'),
	`skill_description` = REPLACE(`skill_description`, '<:attribute-:', '<attribute-'),
	`upper_skill_name` = REPLACE(`upper_skill_name`, '<:attribute-:', '<attribute-'),
	`upper_skill_description` = REPLACE(`upper_skill_description`, '<:attribute-:', '<attribute-');
--> statement-breakpoint
UPDATE `characters` SET
	`skill_name` = REPLACE(`skill_name`, '<:combine-:', '<combine-'),
	`skill_description` = REPLACE(`skill_description`, '<:combine-:', '<combine-'),
	`upper_skill_name` = REPLACE(`upper_skill_name`, '<:combine-:', '<combine-'),
	`upper_skill_description` = REPLACE(`upper_skill_description`, '<:combine-:', '<combine-');
--> statement-breakpoint
UPDATE `characters` SET
	`skill_name` = REPLACE(`skill_name`, '<:stat-:', '<stat-'),
	`skill_description` = REPLACE(`skill_description`, '<:stat-:', '<stat-'),
	`upper_skill_name` = REPLACE(`upper_skill_name`, '<:stat-:', '<stat-'),
	`upper_skill_description` = REPLACE(`upper_skill_description`, '<:stat-:', '<stat-');
--> statement-breakpoint
UPDATE `characters` SET
	`skill_name` = REPLACE(`skill_name`, '<:gauge-:', '<gauge-'),
	`skill_description` = REPLACE(`skill_description`, '<:gauge-:', '<gauge-'),
	`upper_skill_name` = REPLACE(`upper_skill_name`, '<:gauge-:', '<gauge-'),
	`upper_skill_description` = REPLACE(`upper_skill_description`, '<:gauge-:', '<gauge-');
--> statement-breakpoint
UPDATE `characters` SET
	`skill_name` = REPLACE(`skill_name`, '<:character-:', '<character-'),
	`skill_description` = REPLACE(`skill_description`, '<:character-:', '<character-'),
	`upper_skill_name` = REPLACE(`upper_skill_name`, '<:character-:', '<character-'),
	`upper_skill_description` = REPLACE(`upper_skill_description`, '<:character-:', '<character-');
--> statement-breakpoint
UPDATE `characters` SET
	`skill_name` = REPLACE(REPLACE(`skill_name`, '<:percent-buff-:', '<percent-buff-'), '<:percent-debuff-:', '<percent-debuff-'),
	`skill_description` = REPLACE(REPLACE(`skill_description`, '<:percent-buff-:', '<percent-buff-'), '<:percent-debuff-:', '<percent-debuff-'),
	`upper_skill_name` = REPLACE(REPLACE(`upper_skill_name`, '<:percent-buff-:', '<percent-buff-'), '<:percent-debuff-:', '<percent-debuff-'),
	`upper_skill_description` = REPLACE(REPLACE(`upper_skill_description`, '<:percent-buff-:', '<percent-buff-'), '<:percent-debuff-:', '<percent-debuff-');
--> statement-breakpoint
UPDATE `characters` SET
	`skill_name` = REPLACE(REPLACE(REPLACE(REPLACE(`skill_name`, '<:damage-area-:', '<damage-area-'), '<:damage-wide-:', '<damage-wide-'), '<:damage-local-:', '<damage-local-'), '<:damage-homing-:', '<damage-homing-'),
	`skill_description` = REPLACE(REPLACE(REPLACE(REPLACE(`skill_description`, '<:damage-area-:', '<damage-area-'), '<:damage-wide-:', '<damage-wide-'), '<:damage-local-:', '<damage-local-'), '<:damage-homing-:', '<damage-homing-'),
	`upper_skill_name` = REPLACE(REPLACE(REPLACE(REPLACE(`upper_skill_name`, '<:damage-area-:', '<damage-area-'), '<:damage-wide-:', '<damage-wide-'), '<:damage-local-:', '<damage-local-'), '<:damage-homing-:', '<damage-homing-'),
	`upper_skill_description` = REPLACE(REPLACE(REPLACE(REPLACE(`upper_skill_description`, '<:damage-area-:', '<damage-area-'), '<:damage-wide-:', '<damage-wide-'), '<:damage-local-:', '<damage-local-'), '<:damage-homing-:', '<damage-homing-');
--> statement-breakpoint
UPDATE `characters` SET
	`skill_name` = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(`skill_name`, '<:damage-vaporize-:', '<damage-vaporize-'), '<:damage-melt-:', '<damage-melt-'), '<:damage-swirl-:', '<damage-swirl-'), '<:damage-crystallize-:', '<damage-crystallize-'), '<:damage-bloom-:', '<damage-bloom-'), '<:damage-burgeon-:', '<damage-burgeon-'), '<:damage-hyperbloom-:', '<damage-hyperbloom-'), '<:damage-spread-:', '<damage-spread-'),
	`skill_description` = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(`skill_description`, '<:damage-vaporize-:', '<damage-vaporize-'), '<:damage-melt-:', '<damage-melt-'), '<:damage-swirl-:', '<damage-swirl-'), '<:damage-crystallize-:', '<damage-crystallize-'), '<:damage-bloom-:', '<damage-bloom-'), '<:damage-burgeon-:', '<damage-burgeon-'), '<:damage-hyperbloom-:', '<damage-hyperbloom-'), '<:damage-spread-:', '<damage-spread-'),
	`upper_skill_name` = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(`upper_skill_name`, '<:damage-vaporize-:', '<damage-vaporize-'), '<:damage-melt-:', '<damage-melt-'), '<:damage-swirl-:', '<damage-swirl-'), '<:damage-crystallize-:', '<damage-crystallize-'), '<:damage-bloom-:', '<damage-bloom-'), '<:damage-burgeon-:', '<damage-burgeon-'), '<:damage-hyperbloom-:', '<damage-hyperbloom-'), '<:damage-spread-:', '<damage-spread-'),
	`upper_skill_description` = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(`upper_skill_description`, '<:damage-vaporize-:', '<damage-vaporize-'), '<:damage-melt-:', '<damage-melt-'), '<:damage-swirl-:', '<damage-swirl-'), '<:damage-crystallize-:', '<damage-crystallize-'), '<:damage-bloom-:', '<damage-bloom-'), '<:damage-burgeon-:', '<damage-burgeon-'), '<:damage-hyperbloom-:', '<damage-hyperbloom-'), '<:damage-spread-:', '<damage-spread-');
--> statement-breakpoint
UPDATE `characters` SET
	`skill_name` = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(`skill_name`, '<:damage-burning-:', '<damage-burning-'), '<:damage-frozen-:', '<damage-frozen-'), '<:damage-lunar-bloom-:', '<damage-lunar-bloom-'), '<:damage-lunar-charged-:', '<damage-lunar-charged-'), '<:damage-lunar-crystallize-:', '<damage-lunar-crystallize-'), '<:damage-star-electro-:', '<damage-star-electro-'),
	`skill_description` = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(`skill_description`, '<:damage-burning-:', '<damage-burning-'), '<:damage-frozen-:', '<damage-frozen-'), '<:damage-lunar-bloom-:', '<damage-lunar-bloom-'), '<:damage-lunar-charged-:', '<damage-lunar-charged-'), '<:damage-lunar-crystallize-:', '<damage-lunar-crystallize-'), '<:damage-star-electro-:', '<damage-star-electro-'),
	`upper_skill_name` = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(`upper_skill_name`, '<:damage-burning-:', '<damage-burning-'), '<:damage-frozen-:', '<damage-frozen-'), '<:damage-lunar-bloom-:', '<damage-lunar-bloom-'), '<:damage-lunar-charged-:', '<damage-lunar-charged-'), '<:damage-lunar-crystallize-:', '<damage-lunar-crystallize-'), '<:damage-star-electro-:', '<damage-star-electro-'),
	`upper_skill_description` = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(`upper_skill_description`, '<:damage-burning-:', '<damage-burning-'), '<:damage-frozen-:', '<damage-frozen-'), '<:damage-lunar-bloom-:', '<damage-lunar-bloom-'), '<:damage-lunar-charged-:', '<damage-lunar-charged-'), '<:damage-lunar-crystallize-:', '<damage-lunar-crystallize-'), '<:damage-star-electro-:', '<damage-star-electro-');
