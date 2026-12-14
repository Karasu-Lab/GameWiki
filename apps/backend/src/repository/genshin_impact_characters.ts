import { eq, sql, type SQL } from "drizzle-orm";
import { z } from "zod";
import {
  genshinAffiliationSchema,
  genshinElementSchema,
  genshinWeaponTypeSchema,
} from "../data/games/genshin_impact";
import type { GenshinStatus } from "../data/games/genshin_impact";
import type { SourceStatus } from "../data/games/source";
import type { CharacterStatus } from "../game";
import { characters, genshinImpactCharacterStatus } from "../schema";
import { characterFilterSchema, CharacterRepository } from "./characters";

const statusColumns = [
  "hpAtMinLevel",
  "hpAtMaxLevel",
  "attackAtMinLevel",
  "attackAtMaxLevel",
  "defenseAtMinLevel",
  "defenseAtMaxLevel",
  "ascensionStat",
  "ascensionStatAtMaxLevel",
] as const;

const snakeCase = (name: string) =>
  name.replace(/[A-Z]/g, (letter) => `_${letter.toLowerCase()}`);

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

  override async insertStatuses(
    rows: SourceStatus[],
    ids: Map<string, string>,
  ): Promise<void> {
    const values = (rows as GenshinStatus[]).flatMap(
      ({ externalId, ...status }) => {
        const characterId = ids.get(externalId);
        return characterId ? [{ characterId, ...status }] : [];
      },
    );
    const chunkSize = Math.floor(
      this.maxBoundParameters / (statusColumns.length + 1),
    );
    for (let start = 0; start < values.length; start += chunkSize) {
      await this.db
        .insert(genshinImpactCharacterStatus)
        .values(values.slice(start, start + chunkSize))
        .onConflictDoUpdate({
          target: genshinImpactCharacterStatus.characterId,
          set: Object.fromEntries(
            statusColumns.map((column) => [
              column,
              sql.raw(`excluded.${snakeCase(column)}`),
            ]),
          ),
        });
    }
  }

  override async findStatus(
    characterId: string,
  ): Promise<CharacterStatus | null> {
    const [row] = await this.db
      .select()
      .from(genshinImpactCharacterStatus)
      .where(eq(genshinImpactCharacterStatus.characterId, characterId))
      .limit(1);
    return row
      ? {
          hp: { atMinLevel: row.hpAtMinLevel, atMaxLevel: row.hpAtMaxLevel },
          attack: {
            atMinLevel: row.attackAtMinLevel,
            atMaxLevel: row.attackAtMaxLevel,
          },
        }
      : null;
  }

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
