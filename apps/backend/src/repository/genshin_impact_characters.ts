import { eq, type SQL } from "drizzle-orm";
import { z } from "zod";
import {
  genshinAffiliationSchema,
  genshinElementSchema,
  genshinWeaponTypeSchema,
} from "../data/games/genshin_impact";
import { characters } from "../schema";
import { characterFilterSchema, CharacterRepository } from "./characters";

type GenshinImpactFilter = z.infer<typeof characterFilterSchema> & {
  element?: z.infer<typeof genshinElementSchema>;
  weapon_type?: z.infer<typeof genshinWeaponTypeSchema>;
  affiliation?: z.infer<typeof genshinAffiliationSchema>;
};

export class GenshinImpactCharacterRepository extends CharacterRepository<GenshinImpactFilter> {
  readonly game = "genshin-impact";

  override readonly imageHosts = [
    "act-upload.hoyoverse.com",
    "act-webstatic.hoyoverse.com",
    "bbs.hoyolab.com",
    "upload-static.hoyoverse.com",
  ];

  readonly filterSchema = characterFilterSchema.extend({
    element: genshinElementSchema.optional(),
    weapon_type: genshinWeaponTypeSchema.optional(),
    affiliation: genshinAffiliationSchema.optional(),
  });

  protected override conditions({
    element,
    weapon_type,
    affiliation,
  }: GenshinImpactFilter): (SQL | undefined)[] {
    return [
      this.byAttribute(element),
      weapon_type ? eq(characters.weaponType, weapon_type) : undefined,
      affiliation ? eq(characters.affiliation, affiliation) : undefined,
    ];
  }
}
