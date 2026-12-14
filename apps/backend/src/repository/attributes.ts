import { eq } from "drizzle-orm";
import { attributes } from "../schema";
import { Repository } from "./base";

export class AttributeRepository extends Repository<typeof attributes> {
  readonly table = attributes;

  findByGame(game: string) {
    return this.db
      .select()
      .from(attributes)
      .where(eq(attributes.game, game))
      .orderBy(attributes.key);
  }

  async idsByKey(game: string) {
    const rows = await this.findByGame(game);
    return new Map(rows.map(({ id, key }) => [key, id]));
  }
}
