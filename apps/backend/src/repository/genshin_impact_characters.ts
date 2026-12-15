import { eq, sql, type SQL } from "drizzle-orm";
import { z } from "zod";
import {
  genshinAffiliationSchema,
  genshinElementSchema,
  genshinSpecialStats,
  genshinWeaponTypeSchema,
} from "../data/games/genshin_impact";
import type { GenshinStatus } from "../data/games/genshin_impact";
import type { SourceStatus } from "../data/games/source";
import type {
  CharacterStatus,
  CharacterStatusUpdate,
  SkillCategories,
} from "../game";
import {
  characters,
  genshinImpactCharacterReactions,
  genshinImpactCharacterStatus,
} from "../schema";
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
  ...genshinSpecialStats.flatMap(
    ({ column }) => [`${column}AtMinLevel`, `${column}AtMaxLevel`] as const,
  ),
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

  override readonly skillCategories: SkillCategories = {
    skill: "elemental-skill",
    upperSkill: "elemental-burst",
  };

  override readonly supportsReactions = true;

  override async findReactions(characterId: string): Promise<string[]> {
    const rows = await this.db
      .select({ richTextId: genshinImpactCharacterReactions.richTextId })
      .from(genshinImpactCharacterReactions)
      .where(eq(genshinImpactCharacterReactions.characterId, characterId));
    return rows.map(({ richTextId }) => richTextId);
  }

  override async updateReactions(
    characterId: string,
    richTextIds: readonly string[],
  ): Promise<void> {
    await this.db
      .delete(genshinImpactCharacterReactions)
      .where(eq(genshinImpactCharacterReactions.characterId, characterId));
    if (richTextIds.length > 0) {
      await this.db
        .insert(genshinImpactCharacterReactions)
        .values(richTextIds.map((richTextId) => ({ characterId, richTextId })));
    }
  }

  override readonly supportsStatus = true;

  override async updateStatus(
    characterId: string,
    { hp, attack }: CharacterStatusUpdate,
  ): Promise<void> {
    const set = {
      ...(hp?.atMinLevel === undefined
        ? {}
        : { hpAtMinLevel: Math.round(hp.atMinLevel) }),
      ...(hp?.atMaxLevel === undefined
        ? {}
        : { hpAtMaxLevel: Math.round(hp.atMaxLevel) }),
      ...(attack?.atMinLevel === undefined
        ? {}
        : { attackAtMinLevel: Math.round(attack.atMinLevel) }),
      ...(attack?.atMaxLevel === undefined
        ? {}
        : { attackAtMaxLevel: Math.round(attack.atMaxLevel) }),
    };
    if (Object.keys(set).length === 0) {
      return;
    }
    await this.db
      .update(genshinImpactCharacterStatus)
      .set(set)
      .where(eq(genshinImpactCharacterStatus.characterId, characterId));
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
          special: Object.fromEntries(
            genshinSpecialStats.map(({ id, column }) => [
              id,
              {
                atMinLevel: row[`${column}AtMinLevel`],
                atMaxLevel: row[`${column}AtMaxLevel`],
              },
            ]),
          ),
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
