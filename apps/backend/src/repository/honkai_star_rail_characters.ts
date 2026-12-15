import { eq, sql, type SQL } from "drizzle-orm";
import { z } from "zod";
import {
  honkaiStarRailCombatTypeSchema,
  honkaiStarRailFactionSchema,
  honkaiStarRailPathSchema,
  honkaiStarRailSpecialStats,
  type HonkaiStarRailStatus,
} from "../data/games/honkai_star_rail";
import type { SourceStatus } from "../data/games/source";
import type { CharacterStatus, CharacterStatusUpdate } from "../game";
import { characters, honkaiStarRailCharacterStatus } from "../schema";
import { characterFilterSchema, CharacterRepository } from "./characters";

const statusColumns = [
  "hpAtMinLevel",
  "hpAtMaxLevel",
  "attackAtMinLevel",
  "attackAtMaxLevel",
  "defenseAtMinLevel",
  "defenseAtMaxLevel",
  "speedAtMinLevel",
  "speedAtMaxLevel",
  ...honkaiStarRailSpecialStats.flatMap(
    ({ column }) => [`${column}AtMinLevel`, `${column}AtMaxLevel`] as const,
  ),
] as const;

const snakeCase = (name: string) =>
  name.replace(/[A-Z]/g, (letter) => `_${letter.toLowerCase()}`);

type HonkaiStarRailFilter = z.infer<typeof characterFilterSchema> & {
  attribute?: z.infer<typeof honkaiStarRailCombatTypeSchema>;
  weapon_type?: z.infer<typeof honkaiStarRailPathSchema>;
  affiliation?: z.infer<typeof honkaiStarRailFactionSchema>;
};

export class HonkaiStarRailCharacterRepository extends CharacterRepository<HonkaiStarRailFilter> {
  readonly game = "honkai-star-rail";

  override readonly imageHosts = [
    "act-upload.hoyoverse.com",
    "act-webstatic.hoyoverse.com",
    "upload-static.hoyoverse.com",
  ];

  readonly filterSchema = characterFilterSchema.extend({
    attribute: honkaiStarRailCombatTypeSchema.optional(),
    weapon_type: honkaiStarRailPathSchema.optional(),
    affiliation: honkaiStarRailFactionSchema.optional(),
  });

  override async insertStatuses(
    rows: SourceStatus[],
    ids: Map<string, string>,
  ): Promise<void> {
    const values = (rows as HonkaiStarRailStatus[]).flatMap(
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
        .insert(honkaiStarRailCharacterStatus)
        .values(values.slice(start, start + chunkSize))
        .onConflictDoUpdate({
          target: honkaiStarRailCharacterStatus.characterId,
          set: Object.fromEntries(
            statusColumns.map((column) => [
              column,
              sql.raw(`excluded.${snakeCase(column)}`),
            ]),
          ),
        });
    }
  }

  override readonly supportsStatus = true;

  override async updateStatus(
    characterId: string,
    { hp, attack, speed }: CharacterStatusUpdate,
  ): Promise<void> {
    const set = {
      ...(speed?.atMinLevel === undefined
        ? {}
        : { speedAtMinLevel: Math.round(speed.atMinLevel) }),
      ...(speed?.atMaxLevel === undefined
        ? {}
        : { speedAtMaxLevel: Math.round(speed.atMaxLevel) }),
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
      .update(honkaiStarRailCharacterStatus)
      .set(set)
      .where(eq(honkaiStarRailCharacterStatus.characterId, characterId));
  }

  override async findStatus(
    characterId: string,
  ): Promise<CharacterStatus | null> {
    const [row] = await this.db
      .select()
      .from(honkaiStarRailCharacterStatus)
      .where(eq(honkaiStarRailCharacterStatus.characterId, characterId))
      .limit(1);
    return row
      ? {
          hp: { atMinLevel: row.hpAtMinLevel, atMaxLevel: row.hpAtMaxLevel },
          attack: {
            atMinLevel: row.attackAtMinLevel,
            atMaxLevel: row.attackAtMaxLevel,
          },
          speed: {
            atMinLevel: row.speedAtMinLevel,
            atMaxLevel: row.speedAtMaxLevel,
          },
          special: Object.fromEntries(
            honkaiStarRailSpecialStats.map(({ id, column }) => [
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
    attribute,
    weapon_type,
    affiliation,
  }: HonkaiStarRailFilter): (SQL | undefined)[] {
    return [
      this.byAttribute(attribute),
      weapon_type ? eq(characters.weaponType, weapon_type) : undefined,
      affiliation ? eq(characters.affiliation, affiliation) : undefined,
    ];
  }
}
