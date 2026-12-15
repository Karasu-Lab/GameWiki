import { eq, sql, type SQL } from "drizzle-orm";
import { z } from "zod";
import {
  zenlessZoneZeroAttributeSchema,
  zenlessZoneZeroFactionSchema,
  zenlessZoneZeroSpecialStats,
  zenlessZoneZeroSpecialtySchema,
  type ZenlessZoneZeroStatus,
} from "../data/games/zenless_zone_zero";
import type { SourceStatus } from "../data/games/source";
import type { CharacterStatus, CharacterStatusUpdate } from "../game";
import { characters, zenlessZoneZeroCharacterStatus } from "../schema";
import { characterFilterSchema, CharacterRepository } from "./characters";

const statusColumns = [
  "hpAtMinLevel",
  "hpAtMaxLevel",
  "attackAtMinLevel",
  "attackAtMaxLevel",
  "defenseAtMinLevel",
  "defenseAtMaxLevel",
  ...zenlessZoneZeroSpecialStats.flatMap(
    ({ column }) => [`${column}AtMinLevel`, `${column}AtMaxLevel`] as const,
  ),
] as const;

const snakeCase = (name: string) =>
  name.replace(/[A-Z]/g, (letter) => `_${letter.toLowerCase()}`);

type ZenlessZoneZeroFilter = z.infer<typeof characterFilterSchema> & {
  attribute?: z.infer<typeof zenlessZoneZeroAttributeSchema>;
  weapon_type?: z.infer<typeof zenlessZoneZeroSpecialtySchema>;
  affiliation?: z.infer<typeof zenlessZoneZeroFactionSchema>;
};

export class ZenlessZoneZeroCharacterRepository extends CharacterRepository<ZenlessZoneZeroFilter> {
  readonly game = "zenless-zone-zero";

  override readonly imageHosts = [
    "act-upload.hoyoverse.com",
    "act-webstatic.hoyoverse.com",
    "upload-static.hoyoverse.com",
  ];

  readonly filterSchema = characterFilterSchema.extend({
    attribute: zenlessZoneZeroAttributeSchema.optional(),
    weapon_type: zenlessZoneZeroSpecialtySchema.optional(),
    affiliation: zenlessZoneZeroFactionSchema.optional(),
  });

  override async insertStatuses(
    rows: SourceStatus[],
    ids: Map<string, string>,
  ): Promise<void> {
    const values = (rows as ZenlessZoneZeroStatus[]).flatMap(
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
        .insert(zenlessZoneZeroCharacterStatus)
        .values(values.slice(start, start + chunkSize))
        .onConflictDoUpdate({
          target: zenlessZoneZeroCharacterStatus.characterId,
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
      .update(zenlessZoneZeroCharacterStatus)
      .set(set)
      .where(eq(zenlessZoneZeroCharacterStatus.characterId, characterId));
  }

  override async findStatus(
    characterId: string,
  ): Promise<CharacterStatus | null> {
    const [row] = await this.db
      .select()
      .from(zenlessZoneZeroCharacterStatus)
      .where(eq(zenlessZoneZeroCharacterStatus.characterId, characterId))
      .limit(1);
    return row
      ? {
          hp: { atMinLevel: row.hpAtMinLevel, atMaxLevel: row.hpAtMaxLevel },
          attack: {
            atMinLevel: row.attackAtMinLevel,
            atMaxLevel: row.attackAtMaxLevel,
          },
          special: Object.fromEntries(
            zenlessZoneZeroSpecialStats.map(({ id, column }) => [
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
  }: ZenlessZoneZeroFilter): (SQL | undefined)[] {
    return [
      this.byAttribute(attribute),
      weapon_type ? eq(characters.weaponType, weapon_type) : undefined,
      affiliation ? eq(characters.affiliation, affiliation) : undefined,
    ];
  }
}
