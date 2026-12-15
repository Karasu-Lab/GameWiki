import { z } from "zod";
import { localeSchema, type Language } from "../../language";
import {
  CharacterSource,
  type SourceCharacter,
  type SourceCharacters,
  type SourceStatus,
} from "./source";

export const honkaiStarRailCombatTypeSchema = z.enum([
  "physical",
  "fire",
  "ice",
  "lightning",
  "wind",
  "quantum",
  "imaginary",
]);

export const honkaiStarRailPathSchema = z.enum([
  "destruction",
  "hunt",
  "erudition",
  "harmony",
  "nihility",
  "preservation",
  "abundance",
  "remembrance",
  "elation",
]);

export const honkaiStarRailFactionSchema = z.enum([
  "astral-express",
  "herta-space-station",
  "jarilo-vi",
  "xianzhou-luofu",
  "stellaron-hunters",
  "interastral-peace-corporation",
  "knights-of-beauty",
  "masked-fools",
  "garden-of-recollection",
  "penacony",
  "galaxy-rangers",
  "self-annihilator",
  "intelligentsia-guild",
  "xianzhou-zhuming",
  "xianzhou-yaoqing",
  "cosmos",
  "amphoreus",
  "another-world",
  "cremators",
  "xianzhou-yuque",
  "planarcadia",
]);

type Path = z.infer<typeof honkaiStarRailPathSchema>;
type Faction = z.infer<typeof honkaiStarRailFactionSchema>;

const pathByName: Record<string, Path> = {
  Destruction: "destruction",
  Hunt: "hunt",
  Erudition: "erudition",
  Harmony: "harmony",
  Nihility: "nihility",
  Preservation: "preservation",
  Abundance: "abundance",
  Remembrance: "remembrance",
  Elation: "elation",
};

const factionByName: Record<string, Faction> = {
  "Astral Express": "astral-express",
  "Herta Space Station": "herta-space-station",
  "Jarilo-VI": "jarilo-vi",
  "Xianzhou Luofu": "xianzhou-luofu",
  "Stellaron Hunters": "stellaron-hunters",
  "Interastral Peace Corporation": "interastral-peace-corporation",
  "The Knights of Beauty": "knights-of-beauty",
  "Masked Fool": "masked-fools",
  "Garden of Recollection": "garden-of-recollection",
  Penacony: "penacony",
  "Galaxy Ranger": "galaxy-rangers",
  "Self-Annihilator": "self-annihilator",
  "Intelligentsia Guild": "intelligentsia-guild",
  "The Xianzhou Zhuming": "xianzhou-zhuming",
  "The Xianzhou Yaoqing": "xianzhou-yaoqing",
  Cosmos: "cosmos",
  Amphoreus: "amphoreus",
  "Another World": "another-world",
  "The Cremators": "cremators",
  "The Xianzhou Yuque": "xianzhou-yuque",
  Planarcadia: "planarcadia",
};

const filterValueSchema = z.object({
  values: z.array(z.string()),
  value_types: z.array(z.object({ enum_string: z.string() })).optional(),
});

const entrySchema = z.object({
  entry_page_id: z.string(),
  name: z.string(),
  icon_url: z.string(),
  filter_values: z.object({
    character_combat_type: filterValueSchema.optional(),
    character_paths: filterValueSchema.optional(),
    character_rarity: filterValueSchema.optional(),
    character_factions: filterValueSchema.optional(),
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

const ascensionRowSchema = z.tuple([z.string(), z.string(), z.string()]);

const ascensionStageSchema = z.tuple([
  ascensionRowSchema,
  ascensionRowSchema,
  ascensionRowSchema,
  ascensionRowSchema,
]);

const ascensionSnapshotSchema = z.record(
  z.string(),
  z.tuple([ascensionStageSchema, ascensionStageSchema]),
);

const traceSnapshotSchema = z.record(
  z.string(),
  z.record(z.string(), z.object({ desc: z.string() })),
);

const statusSnapshotSchema = z.object({
  ascension: ascensionSnapshotSchema,
  traces: traceSnapshotSchema,
});

export const honkaiStarRailSpecialStats = [
  { id: "crit-rate", column: "critRate", label: "CRIT Rate", base: 5 },
  { id: "crit-damage", column: "critDamage", label: "CRIT DMG", base: 50 },
  {
    id: "attribute-damage-bonus",
    column: "attributeDamageBonus",
    label: "(?:Physical|Fire|Ice|Lightning|Wind|Quantum|Imaginary) DMG",
    base: 0,
  },
  {
    id: "break-effect",
    column: "breakEffect",
    label: "Break Effect",
    base: 0,
  },
  { id: "elation", column: "elation", label: "Elation", base: 0 },
  {
    id: "outgoing-healing",
    column: "outgoingHealing",
    label: "Outgoing Healing",
    base: 0,
  },
  {
    id: "energy-regeneration-rate",
    column: "energyRegenerationRate",
    label: "Energy Regeneration Rate",
    base: 100,
  },
  {
    id: "effect-hit-rate",
    column: "effectHitRate",
    label: "Effect Hit Rate",
    base: 0,
  },
  {
    id: "effect-resistance",
    column: "effectResistance",
    label: "Effect RES",
    base: 0,
  },
] as const;

type SpecialColumn = (typeof honkaiStarRailSpecialStats)[number]["column"];

const textOf = (html: string) =>
  html
    .replace(/<[^>]*>/g, " ")
    .replace(/&nbsp;/g, " ")
    .replace(/\s+/g, " ")
    .trim();

const traceBonus = (descriptions: string[], label: string) => {
  const patterns = [
    new RegExp(`^(?:\\S+'s )?${label} [Ii]ncreases?(?: by)? ([\\d.]+)%?\\.?$`),
    new RegExp(`^Increases ${label} by ([\\d.]+)%?\\.?$`),
  ];
  return descriptions.reduce((total, description) => {
    const value = patterns
      .map((pattern) => description.match(pattern)?.[1])
      .find((value) => value !== undefined);
    return total + Number(value ?? 0);
  }, 0);
};

const rounded = (value: number) => Math.round(value * 10) / 10;

const statValue = (value: string) =>
  z
    .number()
    .int()
    .positive()
    .parse(Number(value.replace(/,/g, "")));

type Entry = z.infer<typeof entrySchema>;

export interface HonkaiStarRailStatus
  extends
    SourceStatus,
    Record<
      `${SpecialColumn}AtMinLevel` | `${SpecialColumn}AtMaxLevel`,
      number
    > {
  hpAtMinLevel: number;
  hpAtMaxLevel: number;
  attackAtMinLevel: number;
  attackAtMaxLevel: number;
  defenseAtMinLevel: number;
  defenseAtMaxLevel: number;
  speedAtMinLevel: number;
  speedAtMaxLevel: number;
}

export class HonkaiStarRailSource extends CharacterSource {
  readonly game = "honkai-star-rail";
  readonly characterLevels = {
    minCharacterLevel: 1,
    maxCharacterLevel: 80,
    defaultMaxCharacterLevel: 80,
    characterLevelCaps: [80],
  };
  readonly rarities = [
    { rarity: 4, color: "#B711BD" },
    { rarity: 5, color: "#e8d60e" },
  ];
  private readonly baseLocale: Language = "en-us";

  private splashArtOf(detail: unknown) {
    const component = entryPageSchema
      .parse(detail)
      .data.page.modules.flatMap(({ components }) => components)
      .find(({ component_id }) => component_id === "gallery_character");
    if (!component) {
      return null;
    }
    const { list } = gallerySchema.parse(JSON.parse(component.data));
    const find = (prefix: string) =>
      list.find(({ key }) => key.replace(/\s+/g, " ").startsWith(prefix))?.img;
    return find("Splash Art") ?? find("Avatar") ?? null;
  }

  private toCharacter(entry: Entry, detail: unknown): SourceCharacter {
    const {
      character_combat_type: combatType,
      character_paths: path,
      character_rarity: rarity,
      character_factions: faction,
    } = entry.filter_values;
    const attribute = combatType?.value_types?.[0]?.enum_string;
    const rarityDigits = rarity?.values[0]?.match(/\d+/);
    return {
      game: this.game,
      externalId: entry.entry_page_id,
      attribute: attribute
        ? honkaiStarRailCombatTypeSchema.parse(attribute)
        : null,
      weaponType: pathByName[path?.values[0] ?? ""] ?? null,
      affiliation: factionByName[faction?.values[0] ?? ""] ?? null,
      rarity: rarityDigits ? Number(rarityDigits[0]) : null,
      iconUrl: entry.icon_url || null,
      thumbnailUrl: detail === undefined ? null : this.splashArtOf(detail),
    };
  }

  override parseStatuses(snapshot: unknown): HonkaiStarRailStatus[] {
    const { ascension, traces } = statusSnapshotSchema.parse(snapshot);
    return Object.entries(ascension).map(([externalId, [first, last]]) => {
      const descriptions = Object.values(traces[externalId] ?? {}).map(
        ({ desc }) => textOf(desc),
      );
      const special = Object.fromEntries(
        honkaiStarRailSpecialStats.flatMap(({ column, label, base }) => [
          [`${column}AtMinLevel`, base],
          [
            `${column}AtMaxLevel`,
            rounded(base + traceBonus(descriptions, label)),
          ],
        ]),
      ) as Record<
        `${SpecialColumn}AtMinLevel` | `${SpecialColumn}AtMaxLevel`,
        number
      >;
      return {
        ...special,
        externalId,
        hpAtMinLevel: statValue(first[0][1]),
        hpAtMaxLevel: statValue(last[0][1]),
        attackAtMinLevel: statValue(first[1][1]),
        attackAtMaxLevel: statValue(last[1][1]),
        defenseAtMinLevel: statValue(first[2][1]),
        defenseAtMaxLevel: statValue(last[2][1]),
        speedAtMinLevel: statValue(first[3][1]),
        speedAtMaxLevel:
          statValue(last[3][1]) + traceBonus(descriptions, "SPD"),
      };
    });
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
