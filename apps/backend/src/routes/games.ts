import { Elysia } from "elysia";
import { z } from "zod";
import type { CharacterSource } from "../data/games/source";
import { gameSchema } from "../game";
import type { GameRepository } from "../repository/games";

export const games = (
  repository: GameRepository,
  sources: readonly CharacterSource[],
) =>
  new Elysia({ prefix: "/api/v1/games" }).get("/", async () =>
    z.array(gameSchema).parse(
      (await repository.findAll()).flatMap((row) => {
        const source = sources.find(({ game }) => game === row.id);
        return source
          ? [{ ...row, ...source.characterLevels, rarities: source.rarities }]
          : [];
      }),
    ),
  );
