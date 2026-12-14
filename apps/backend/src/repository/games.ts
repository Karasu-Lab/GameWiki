import { games } from "../schema";
import { Repository } from "./base";

export class GameRepository extends Repository<typeof games> {
  readonly table = games;

  findAll() {
    return this.db.select().from(games).orderBy(games.id);
  }
}
