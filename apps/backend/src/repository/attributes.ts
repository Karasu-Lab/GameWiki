import { and, eq, getTableColumns, sql } from "drizzle-orm";
import { alias } from "drizzle-orm/sqlite-core";
import { localeSchema, type Language } from "../language";
import { attributes, attributeTranslations } from "../schema";
import { Repository } from "./base";

export class AttributeRepository extends Repository<typeof attributes> {
  readonly table = attributes;

  findByGame(game: string, language: Language = localeSchema.options[0]) {
    const localized = alias(attributeTranslations, "localized");
    const fallback = alias(attributeTranslations, "fallback");
    return this.db
      .select({
        ...getTableColumns(attributes),
        name: sql<string | null>`coalesce(${localized.name}, ${fallback.name})`,
      })
      .from(attributes)
      .leftJoin(
        localized,
        and(
          eq(localized.attributeId, attributes.id),
          eq(localized.locale, language),
        ),
      )
      .leftJoin(
        fallback,
        and(
          eq(fallback.attributeId, attributes.id),
          eq(fallback.locale, localeSchema.options[0]),
        ),
      )
      .where(eq(attributes.game, game))
      .orderBy(attributes.key);
  }

  async idsByKey(game: string) {
    const rows = await this.findByGame(game);
    return new Map(rows.map(({ id, key }) => [key, id]));
  }
}
