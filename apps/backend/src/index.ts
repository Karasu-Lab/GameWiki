import { Elysia } from "elysia";
import { CdnClient } from "./cdn";
import { GenshinImpactSource } from "./data/games/genshin_impact";
import { WutheringWavesSource } from "./data/games/wuthering_waves";
import { HonkaiStarRailSource } from "./data/games/honkai_star_rail";
import { HonkaiStarRailCharacterRepository } from "./repository/honkai_star_rail_characters";
import { ZenlessZoneZeroSource } from "./data/games/zenless_zone_zero";
import { ZenlessZoneZeroCharacterRepository } from "./repository/zenless_zone_zero_characters";
import { cors } from "./cors";
import { envelope } from "./envelope";
import { environment } from "./environment";
import { favicon } from "./favicon";
import { ImagePipeline } from "./images";
import { ImageRepository } from "./repository/images";
import { AttributeRepository } from "./repository/attributes";
import { CharacterTranslationRepository } from "./repository/character_translations";
import { GenshinImpactCharacterRepository } from "./repository/genshin_impact_characters";
import { GameRepository } from "./repository/games";
import { SpecialGaugeRepository } from "./repository/special_gauges";
import { GenshinImpactReactionRepository } from "./repository/genshin_impact_reactions";
import { GenshinImpactStatRepository } from "./repository/genshin_impact_stats";
import { ZenlessZoneZeroStatRepository } from "./repository/zenless_zone_zero_stats";
import { HonkaiStarRailStatRepository } from "./repository/honkai_star_rail_stats";
import { WutheringWavesCharacterRepository } from "./repository/wuthering_waves_characters";
import { attributes } from "./routes/attributes";
import { characters } from "./routes/characters";
import { games } from "./routes/games";

const attributeRepository = new AttributeRepository();
const sources = [
  new GenshinImpactSource(),
  new WutheringWavesSource(),
  new HonkaiStarRailSource(),
  new ZenlessZoneZeroSource(),
];
const reactions = [new GenshinImpactReactionRepository()];
const stats = [
  new GenshinImpactStatRepository(),
  new HonkaiStarRailStatRepository(),
  new ZenlessZoneZeroStatRepository(),
];
const characterRepositories = [
  new GenshinImpactCharacterRepository(),
  new WutheringWavesCharacterRepository(),
  new HonkaiStarRailCharacterRepository(),
  new ZenlessZoneZeroCharacterRepository(),
];
const images = new ImagePipeline(
  new ImageRepository(),
  new CdnClient(environment.CDN_URL, environment.CDN_HOST),
  characterRepositories,
);

const app = new Elysia()
  .use(cors("https://wiki.hoyolab.com"))
  .use(envelope)
  .use(favicon)
  .use(
    characters(
      characterRepositories,
      new CharacterTranslationRepository(),
      sources,
      attributeRepository,
      reactions,
      stats,
      new SpecialGaugeRepository(),
      images,
    ),
  )
  .use(
    games(
      new GameRepository(),
      sources,
      reactions,
      attributeRepository,
      characterRepositories,
      stats,
    ),
  )
  .use(
    attributes(
      sources.map(({ game }) => game),
      attributeRepository,
    ),
  )
  .listen(environment.PORT);

console.log(`Listening on ${app.server?.url}`);
