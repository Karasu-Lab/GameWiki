import { z } from "zod";
import { localeSchema, type Language } from "../../language";
import {
  CharacterSource,
  type SourceCharacter,
  type SourceCharacters,
  type SourceStatus,
} from "./source";

export const genshinElementSchema = z.enum([
  "pyro",
  "hydro",
  "dendro",
  "electro",
  "anemo",
  "cryo",
  "geo",
]);

export const genshinWeaponTypeSchema = z.enum([
  "sword",
  "claymore",
  "bow",
  "catalyst",
  "polearm",
]);

export const genshinAffiliationSchema = z.enum([
  "mondstadt",
  "liyue",
  "inazuma",
  "sumeru",
  "fontaine",
  "natlan",
  "nod-krai",
  "snezhnaya",
  "other",
]);

export const genshinFilterKeySchema = z.enum([
  "character_vision",
  "character_weapon",
  "character_region",
  "character_property",
  "character_rarity",
]);

export const genshinFilterValueSchema = z.object({
  values: z.array(z.string()),
  value_types: z
    .array(
      z.object({
        id: z.string(),
        value: z.string(),
        mi18n_key: z.string(),
        icon: z.string(),
        enum_string: z.string(),
      }),
    )
    .optional(),
  key: z.string().nullable(),
});

export const genshinEntrySchema = z.object({
  entry_page_id: z.string(),
  name: z.string(),
  icon_url: z.string(),
  display_field: z.record(z.string(), z.unknown()),
  filter_values: z.partialRecord(
    genshinFilterKeySchema,
    genshinFilterValueSchema,
  ),
  desc: z.string(),
});

export const genshinEntryPageListResponseSchema = z.object({
  retcode: z.number(),
  message: z.string(),
  data: z.object({
    list: z.array(genshinEntrySchema),
    total: z.coerce.number().int().nonnegative(),
  }),
});

export const genshinEntryPageResponseSchema = z.object({
  data: z.object({
    page: z.object({
      modules: z.array(
        z.object({
          components: z.array(
            z.object({ component_id: z.string(), data: z.string() }),
          ),
        }),
      ),
    }),
  }),
});

export const genshinGalleryCharacterSchema = z.object({
  pic: z.string(),
  list: z.array(z.object({ key: z.string(), img: z.string() })),
});

const genshinAscensionRowSchema = z.tuple([z.string(), z.string(), z.string()]);

const genshinAscensionStageSchema = z.tuple([
  genshinAscensionRowSchema,
  genshinAscensionRowSchema,
  genshinAscensionRowSchema,
  genshinAscensionRowSchema,
]);

export const genshinAscensionSnapshotSchema = z.record(
  z.string(),
  z.tuple([genshinAscensionStageSchema, genshinAscensionStageSchema]),
);

export const genshinSpecialStats = [
  {
    id: "elemental-mastery",
    column: "elementalMastery",
    label: /^Elemental Mastery$/,
    base: 0,
  },
  {
    id: "energy-recharge",
    column: "energyRecharge",
    label: /^Energy Recharge$/,
    base: 100,
  },
  {
    id: "crit-rate",
    column: "critRate",
    label: /^CRIT Rate( Bonus)?$/,
    base: 5,
  },
  {
    id: "crit-damage",
    column: "critDamage",
    label: /^CRIT DMG( Bonus)?$/,
    base: 50,
  },
  {
    id: "elemental-damage-bonus",
    column: "elementalDamageBonus",
    label: /^(Pyro|Hydro|Dendro|Electro|Anemo|Cryo|Geo) DMG Bonus$/,
    base: 0,
  },
] as const;

type GenshinSpecialColumn = (typeof genshinSpecialStats)[number]["column"];

type GenshinSpecialStatus = Record<
  `${GenshinSpecialColumn}AtMinLevel` | `${GenshinSpecialColumn}AtMaxLevel`,
  number
>;

export interface GenshinStatus extends SourceStatus, GenshinSpecialStatus {
  hpAtMinLevel: number;
  hpAtMaxLevel: number;
  attackAtMinLevel: number;
  attackAtMaxLevel: number;
  defenseAtMinLevel: number;
  defenseAtMaxLevel: number;
  ascensionStat: string;
  ascensionStatAtMaxLevel: number;
}

const ascensionNumber = (value: string) => {
  const parsed = Number(value.replace(/[,%]/g, ""));
  if (value.trim() === "" || !Number.isFinite(parsed)) {
    throw new Error(`Invalid ascension value: "${value}"`);
  }
  return parsed;
};

export type GenshinEntry = z.infer<typeof genshinEntrySchema>;

export class GenshinImpactSource extends CharacterSource {
  readonly game = "genshin-impact";
  readonly characterLevels = {
    minCharacterLevel: 1,
    maxCharacterLevel: 100,
    defaultMaxCharacterLevel: 90,
    characterLevelCaps: [90, 95, 100],
  };
  readonly rarities = [
    { rarity: 4, color: "#B711BD" },
    { rarity: 5, color: "#e8d60e" },
  ];
  protected readonly baseLocale: Language = "en-us";

  private avatarOf(detail: unknown) {
    const component = genshinEntryPageResponseSchema
      .parse(detail)
      .data.page.modules.flatMap(({ components }) => components)
      .find(({ component_id }) => component_id === "gallery_character");
    if (!component) {
      return null;
    }
    return (
      genshinGalleryCharacterSchema
        .parse(JSON.parse(component.data))
        .list.find(({ key }) => key === "Avatar")?.img ?? null
    );
  }

  private firstValue(
    entry: GenshinEntry,
    key: z.infer<typeof genshinFilterKeySchema>,
  ) {
    return entry.filter_values[key]?.values[0] ?? null;
  }

  private enumValue<T extends z.ZodType<string>>(
    schema: T,
    entry: GenshinEntry,
    key: z.infer<typeof genshinFilterKeySchema>,
  ) {
    const value = this.firstValue(entry, key);
    return value === null ? null : schema.parse(value.toLowerCase());
  }

  toCharacter(entry: GenshinEntry, detail: unknown): SourceCharacter {
    const rarity = this.firstValue(entry, "character_rarity")?.match(/^\d+/);
    return {
      game: this.game,
      externalId: entry.entry_page_id,
      attribute: this.enumValue(
        genshinElementSchema,
        entry,
        "character_vision",
      ),
      weaponType: this.enumValue(
        genshinWeaponTypeSchema,
        entry,
        "character_weapon",
      ),
      affiliation: this.enumValue(
        genshinAffiliationSchema,
        entry,
        "character_region",
      ),
      rarity: rarity ? Number(rarity[0]) : null,
      iconUrl: entry.icon_url || null,
      thumbnailUrl: detail === undefined ? null : this.avatarOf(detail),
    };
  }

  override parseStatuses(snapshot: unknown): GenshinStatus[] {
    return Object.entries(genshinAscensionSnapshotSchema.parse(snapshot)).map(
      ([externalId, [first, last]]) => {
        const atMinLevel = (stage: number) => ascensionNumber(first[stage]![2]);
        const atMaxLevel = (stage: number) => ascensionNumber(last[stage]![1]);
        const ascensionStat = first[3]![0];
        const special = Object.fromEntries(
          genshinSpecialStats.flatMap(({ column, label, base }) => {
            const bonus = label.test(ascensionStat) ? atMaxLevel(3) : 0;
            return [
              [`${column}AtMinLevel`, base],
              [`${column}AtMaxLevel`, Math.round((base + bonus) * 10) / 10],
            ];
          }),
        ) as GenshinSpecialStatus;
        return {
          ...special,
          externalId,
          hpAtMinLevel: atMinLevel(0),
          hpAtMaxLevel: atMaxLevel(0),
          attackAtMinLevel: atMinLevel(1),
          attackAtMaxLevel: atMaxLevel(1),
          defenseAtMinLevel: atMinLevel(2),
          defenseAtMaxLevel: atMaxLevel(2),
          ascensionStat,
          ascensionStatAtMaxLevel: atMaxLevel(3),
        };
      },
    );
  }

  parseSnapshots(
    snapshots: Partial<Record<Language, unknown>>,
    details: Record<string, unknown>,
  ): SourceCharacters {
    const entriesByLocale = localeSchema.options.flatMap((locale) =>
      snapshots[locale] === undefined
        ? []
        : [
            {
              locale,
              entries: genshinEntryPageListResponseSchema.parse(
                snapshots[locale],
              ).data.list,
            },
          ],
    );

    return {
      characters: entriesByLocale
        .filter(({ locale }) => locale === this.baseLocale)
        .flatMap(({ entries }) =>
          entries.map((entry) =>
            this.toCharacter(entry, details[entry.entry_page_id]),
          ),
        ),
      translations: entriesByLocale.flatMap(({ locale, entries }) =>
        entries.map((entry) => ({
          externalId: entry.entry_page_id,
          locale,
          name: entry.name,
        })),
      ),
    };
  }
}
