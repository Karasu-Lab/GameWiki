import { z } from "zod";
import { localeSchema, type Language } from "../../language";
import {
  CharacterSource,
  type SourceCharacter,
  type SourceCharacters,
  type SourceStatus,
} from "./source";

export const zenlessZoneZeroAttributeSchema = z.enum([
  "physical",
  "fire",
  "ice",
  "electric",
  "ether",
  "wind",
  "frost",
  "auric-ink",
  "honed-edge",
  "lumiflux",
]);

export const zenlessZoneZeroSpecialtySchema = z.enum([
  "attack",
  "stun",
  "anomaly",
  "support",
  "defense",
  "rupture",
  "armorer",
]);

export const zenlessZoneZeroFactionSchema = z.enum([
  "cunning-hares",
  "victoria-housekeeping",
  "belobog-heavy-industries",
  "sons-of-calydon",
  "hollow-special-operations-section-6",
  "criminal-investigation-special-response-team",
  "obol-squad",
  "silver-squad",
  "stars-of-lyra",
  "mockingbird",
  "yunkui-summit",
  "spook-shack",
  "angels-of-delusion",
  "phaethon",
  "external-strategy-department",
  "covenant-of-dayat",
  "airspace-patrol-department",
  "flint-workshop",
  "krampus-compliance-authority",
  "metropolitan-order-division",
  "roscaelifer",
  "unknown-realm",
]);

type Attribute = z.infer<typeof zenlessZoneZeroAttributeSchema>;
type Specialty = z.infer<typeof zenlessZoneZeroSpecialtySchema>;
type Faction = z.infer<typeof zenlessZoneZeroFactionSchema>;

const attributeByName: Record<string, Attribute> = {
  Physical: "physical",
  Fire: "fire",
  Ice: "ice",
  Electric: "electric",
  Ether: "ether",
  Wind: "wind",
  "Frost Attribute": "frost",
  "Auric Ink": "auric-ink",
  "Honed Edge": "honed-edge",
  Lumiflux: "lumiflux",
};

const specialtyByName: Record<string, Specialty> = {
  Attack: "attack",
  Stun: "stun",
  Anomaly: "anomaly",
  Support: "support",
  Defense: "defense",
  Rupture: "rupture",
  Armorer: "armorer",
};

const factionByName: Record<string, Faction> = {
  "Cunning Hares": "cunning-hares",
  "Victoria Housekeeping Co.": "victoria-housekeeping",
  "Belobog Heavy Industries": "belobog-heavy-industries",
  "Sons of Calydon": "sons-of-calydon",
  "Hollow Special Operations Section 6": "hollow-special-operations-section-6",
  "Public Security: Criminal Investigation Special Response Team":
    "criminal-investigation-special-response-team",
  "Defense Force - Obol Squad": "obol-squad",
  "Defense Force - Silver Squad": "silver-squad",
  "Stars of Lyra": "stars-of-lyra",
  Mockingbird: "mockingbird",
  "Yunkui Summit": "yunkui-summit",
  "Spook Shack": "spook-shack",
  "Angels of Delusion": "angels-of-delusion",
  Phaethon: "phaethon",
  "External Strategy Department": "external-strategy-department",
  "Covenant of Dayat": "covenant-of-dayat",
  "Airspace Patrol Department": "airspace-patrol-department",
  "Flint Workshop": "flint-workshop",
  "Krampus Compliance Authority": "krampus-compliance-authority",
  "Public Security: Metropolitan Order Division": "metropolitan-order-division",
  Roscaelifer: "roscaelifer",
  "Unknown Realm": "unknown-realm",
};

const rarityByName: Record<string, number> = { S: 5, A: 4 };

const nameOf = (filter: { values: string[] } | undefined) =>
  filter?.values[0]?.replace(/\s+/g, " ").trim() ?? "";

const filterValueSchema = z.object({ values: z.array(z.string()) });

const entrySchema = z.object({
  entry_page_id: z.string(),
  name: z.string(),
  icon_url: z.string(),
  filter_values: z.object({
    agent_stats: filterValueSchema.optional(),
    agent_specialties: filterValueSchema.optional(),
    agent_rarity: filterValueSchema.optional(),
    agent_faction: filterValueSchema.optional(),
  }),
});

const entryPageListSchema = z.object({
  data: z.object({ list: z.array(entrySchema) }),
});

const entryPageSchema = z.object({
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

const gallerySchema = z.object({
  list: z.array(z.object({ key: z.string(), img: z.string() })),
});

const ascensionStageSchema = z.array(z.array(z.string()).min(2));

const ascensionSnapshotSchema = z.record(
  z.string(),
  z.tuple([ascensionStageSchema, ascensionStageSchema]),
);

export const zenlessZoneZeroSpecialStats = [
  { id: "crit-rate", column: "critRate", label: "会心率", base: 5 },
  { id: "crit-damage", column: "critDamage", label: "会心ダメージ", base: 50 },
  { id: "impact", column: "impact", label: "衝撃力", base: 0 },
  {
    id: "anomaly-mastery",
    column: "anomalyMastery",
    label: "異常掌握",
    base: 0,
  },
  {
    id: "anomaly-proficiency",
    column: "anomalyProficiency",
    label: "異常マスタリー",
    base: 0,
  },
  { id: "pen-ratio", column: "penRatio", label: "貫通率", base: 0 },
  { id: "pen", column: "pen", label: null, base: 0 },
  {
    id: "energy-regeneration",
    column: "energyRegeneration",
    label: "エネルギー自動回復",
    base: 0,
  },
  {
    id: "attribute-damage-bonus",
    column: "attributeDamageBonus",
    label: null,
    base: 0,
  },
] as const;

type SpecialColumn = (typeof zenlessZoneZeroSpecialStats)[number]["column"];

type SpecialStatus = Record<
  `${SpecialColumn}AtMinLevel` | `${SpecialColumn}AtMaxLevel`,
  number
>;

const statPattern = /^\d[\d,]*(\.\d+)?%?$/;

const statOf = (stage: string[][], label: string) => {
  const value = stage
    .find(([key]) => key === label)
    ?.slice(1)
    .find((value) => statPattern.test(value));
  return value === undefined ? null : Number(value.replace(/[,%]/g, ""));
};

type Entry = z.infer<typeof entrySchema>;

export interface ZenlessZoneZeroStatus extends SourceStatus, SpecialStatus {
  hpAtMinLevel: number;
  hpAtMaxLevel: number;
  attackAtMinLevel: number;
  attackAtMaxLevel: number;
  defenseAtMinLevel: number;
  defenseAtMaxLevel: number;
}

export class ZenlessZoneZeroSource extends CharacterSource {
  readonly game = "zenless-zone-zero";
  readonly characterLevels = {
    minCharacterLevel: 1,
    maxCharacterLevel: 60,
    defaultMaxCharacterLevel: 60,
    characterLevelCaps: [60],
  };
  readonly rarities = [
    { rarity: 4, color: "#B711BD" },
    { rarity: 5, color: "#e8d60e" },
  ];
  private readonly baseLocale: Language = "en-us";

  private portraitOf(detail: unknown) {
    const component = entryPageSchema
      .parse(detail)
      .data.page.modules.flatMap(({ components }) => components)
      .find(({ component_id }) => component_id === "gallery_character");
    if (!component) {
      return null;
    }
    const images = gallerySchema
      .parse(JSON.parse(component.data))
      .list.filter(({ img }) => img.trim() !== "");
    const portrait = images.find(
      ({ key }) => !key.startsWith("Agent Record") && !key.includes("|"),
    );
    return (portrait ?? images[0])?.img.trim() ?? null;
  }

  private toCharacter(entry: Entry, detail: unknown): SourceCharacter {
    const {
      agent_stats: attribute,
      agent_specialties: specialty,
      agent_rarity: rarity,
      agent_faction: faction,
    } = entry.filter_values;
    return {
      game: this.game,
      externalId: entry.entry_page_id,
      attribute: attributeByName[nameOf(attribute)] ?? null,
      weaponType: specialtyByName[nameOf(specialty)] ?? null,
      affiliation: factionByName[nameOf(faction)] ?? null,
      rarity: rarityByName[nameOf(rarity)] ?? null,
      iconUrl: entry.icon_url.trim() || null,
      thumbnailUrl: detail === undefined ? null : this.portraitOf(detail),
    };
  }

  override parseStatuses(snapshot: unknown): ZenlessZoneZeroStatus[] {
    return Object.entries(ascensionSnapshotSchema.parse(snapshot)).flatMap(
      ([externalId, [first, last]]) => {
        const hpAtMinLevel = statOf(first, "HP");
        const hpAtMaxLevel = statOf(last, "HP");
        const attackAtMinLevel = statOf(first, "攻撃力");
        const attackAtMaxLevel = statOf(last, "攻撃力");
        const defenseAtMinLevel = statOf(first, "防御力");
        const defenseAtMaxLevel = statOf(last, "防御力");
        const special = Object.fromEntries(
          zenlessZoneZeroSpecialStats.flatMap(({ column, label, base }) => {
            const value =
              (label === null ? null : statOf(first, label)) ?? base;
            return [
              [`${column}AtMinLevel`, value],
              [`${column}AtMaxLevel`, value],
            ];
          }),
        ) as SpecialStatus;
        return hpAtMinLevel === null ||
          hpAtMaxLevel === null ||
          attackAtMinLevel === null ||
          attackAtMaxLevel === null ||
          defenseAtMinLevel === null ||
          defenseAtMaxLevel === null
          ? []
          : [
              {
                ...special,
                externalId,
                hpAtMinLevel,
                hpAtMaxLevel,
                attackAtMinLevel,
                attackAtMaxLevel,
                defenseAtMinLevel,
                defenseAtMaxLevel,
              },
            ];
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
              entries: entryPageListSchema.parse(snapshots[locale]).data.list,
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
