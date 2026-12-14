import { Elysia } from "elysia";
import { z } from "zod";
import { gameSchema } from "../game";
import type { GameRepository } from "../repository/games";

export const games = (repository: GameRepository) =>
  new Elysia({ prefix: "/api/v1/games" }).get("/", async () =>
    z.array(gameSchema).parse(await repository.findAll()),
  );
