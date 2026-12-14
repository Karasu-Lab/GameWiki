import { Elysia } from "elysia";
import { GenshinImpactSource } from "./data/games/genshin_impact";
import { WutheringWavesSource } from "./data/games/wuthering_waves";
import { cors } from "./cors";
import { envelope } from "./envelope";
import { environment } from "./environment";
import { favicon } from "./favicon";
import { AttributeRepository } from "./repository/attributes";
import { CharacterTranslationRepository } from "./repository/character_translations";
import { GenshinImpactCharacterRepository } from "./repository/genshin_impact_characters";
import { GameRepository } from "./repository/games";
import { WutheringWavesCharacterRepository } from "./repository/wuthering_waves_characters";
import { attributes } from "./routes/attributes";
import { characters } from "./routes/characters";
import { games } from "./routes/games";

const attributeRepository = new AttributeRepository();
const sources = [new GenshinImpactSource(), new WutheringWavesSource()];

const app = new Elysia()
  .use(cors("https://wiki.hoyolab.com"))
  .use(envelope)
  .use(favicon)
  .use(
    characters(
      [
        new GenshinImpactCharacterRepository(),
        new WutheringWavesCharacterRepository(),
      ],
      new CharacterTranslationRepository(),
      sources,
      attributeRepository,
    ),
  )
  .use(games(new GameRepository()))
  .use(
    attributes(
      sources.map(({ game }) => game),
      attributeRepository,
    ),
  )
  .listen(environment.PORT);

console.log(`Listening on ${app.server?.url}`);
