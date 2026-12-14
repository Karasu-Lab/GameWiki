import { eq, type SQL } from "drizzle-orm";
import { z } from "zod";
import {
  wutheringWavesAttributeSchema,
  wutheringWavesOriginSchema,
  wutheringWavesWeaponTypeSchema,
} from "../data/games/wuthering_waves";
import { characters } from "../schema";
import { characterFilterSchema, CharacterRepository } from "./characters";

type WutheringWavesFilter = z.infer<typeof characterFilterSchema> & {
  attribute?: z.infer<typeof wutheringWavesAttributeSchema>;
  weapon_type?: z.infer<typeof wutheringWavesWeaponTypeSchema>;
  affiliation?: z.infer<typeof wutheringWavesOriginSchema>;
};

export class WutheringWavesCharacterRepository extends CharacterRepository<WutheringWavesFilter> {
  readonly game = "wuthering-waves";

  override readonly imageHosts = ["cdn.wikiwiki.jp"];

  readonly filterSchema = characterFilterSchema.extend({
    attribute: wutheringWavesAttributeSchema.optional(),
    weapon_type: wutheringWavesWeaponTypeSchema.optional(),
    affiliation: wutheringWavesOriginSchema.optional(),
  });

  protected override conditions({
    attribute,
    weapon_type,
    affiliation,
  }: WutheringWavesFilter): (SQL | undefined)[] {
    return [
      this.byAttribute(attribute),
      weapon_type ? eq(characters.weaponType, weapon_type) : undefined,
      affiliation ? eq(characters.affiliation, affiliation) : undefined,
    ];
  }
}
