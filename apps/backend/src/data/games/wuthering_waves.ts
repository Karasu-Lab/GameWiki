import { z } from "zod";
import type { Language } from "../../language";
import {
  CharacterSource,
  type SourceCharacter,
  type SourceCharacters,
} from "./source";

export const wutheringWavesAttributeSchema = z.enum([
  "glacio",
  "fusion",
  "electro",
  "aero",
  "spectro",
  "havoc",
]);

export const wutheringWavesWeaponTypeSchema = z.enum([
  "broadblade",
  "sword",
  "pistols",
  "gauntlets",
  "rectifier",
]);

export const wutheringWavesOriginSchema = z.enum([
  "huanglong",
  "new-union",
  "rinascita",
  "black-shores",
  "lahai-roi",
  "seven-hills",
  "ashinohara",
  "cities-union",
]);

const attributeByName = z
  .enum(["凝縮", "焦熱", "電導", "気動", "回折", "消滅"])
  .transform(
    (name) =>
      ({
        凝縮: "glacio",
        焦熱: "fusion",
        電導: "electro",
        気動: "aero",
        回折: "spectro",
        消滅: "havoc",
      })[name],
  );

const weaponTypeByName = z
  .enum(["長刃", "迅刀", "拳銃", "手甲", "増幅器"])
  .transform(
    (name) =>
      ({
        長刃: "broadblade",
        迅刀: "sword",
        拳銃: "pistols",
        手甲: "gauntlets",
        増幅器: "rectifier",
      })[name],
  );

const originByName = z.string().transform((name) => {
  const origins: Record<string, z.infer<typeof wutheringWavesOriginSchema>> = {
    瑝瓏: "huanglong",
    ネオユニオン: "new-union",
    リナシータ: "rinascita",
    ブラックショア: "black-shores",
    ラハイロイ: "lahai-roi",
    "セブン・ヒルズ": "seven-hills",
    葦ノ原: "ashinohara",
    シティーズユニオン: "cities-union",
  };
  return origins[name] ?? null;
});

export const wutheringWavesEntrySchema = z.object({
  name: z.string(),
  english: z.string(),
  rarity: z.number().int().min(1).max(5),
  attribute: attributeByName,
  weapon: weaponTypeByName,
  origin: originByName,
});

export const wutheringWavesSnapshotSchema = z.object({
  iconBase: z.string(),
  icons: z.record(z.string(), z.string()),
  thumbnailBase: z.string(),
  thumbnails: z.record(z.string(), z.string()),
  characters: z.array(wutheringWavesEntrySchema),
});

export class WutheringWavesSource extends CharacterSource {
  readonly game = "wuthering-waves";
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

  parseSnapshots(
    snapshots: Partial<Record<Language, unknown>>,
  ): SourceCharacters {
    const { iconBase, icons, thumbnailBase, thumbnails, characters } =
      wutheringWavesSnapshotSchema.parse(snapshots["ja-jp"]);

    return {
      characters: characters.map((entry): SourceCharacter => ({
        game: this.game,
        externalId: entry.name,
        attribute: entry.attribute,
        weaponType: entry.weapon,
        affiliation: entry.origin,
        rarity: entry.rarity,
        iconUrl: icons[entry.name] ? iconBase + icons[entry.name] : null,
        thumbnailUrl: thumbnails[entry.name]
          ? thumbnailBase + thumbnails[entry.name]
          : null,
      })),
      translations: characters.flatMap((entry) => [
        { externalId: entry.name, locale: "ja-jp", name: entry.name },
        { externalId: entry.name, locale: "en-us", name: entry.english },
      ]),
    };
  }
}
