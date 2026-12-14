import {
  and,
  eq,
  exists,
  getTableColumns,
  like,
  sql,
  type SQL,
} from "drizzle-orm";
import { alias } from "drizzle-orm/sqlite-core";
import { createInsertSchema } from "drizzle-zod";
import { z } from "zod";
import { localeSchema, type Language } from "../language";
import { characters, characterTranslations, type NewCharacter } from "../schema";
import { urlSchema } from "../url";
import { Repository, type PageRange } from "./base";

export const characterInsertSchema = createInsertSchema(characters, {
  iconUrl: urlSchema.nullish(),
  thumbnailUrl: urlSchema.nullish(),
});

export const characterFilterSchema = z.object({
  name: z.string().optional(),
});

export type CharacterFilter = z.infer<typeof characterFilterSchema>;

export abstract class CharacterRepository<
  TFilter extends CharacterFilter = CharacterFilter,
> extends Repository<typeof characters> {
  readonly table = characters;

  abstract readonly game: string;
  abstract readonly filterSchema: z.ZodType<TFilter>;

  protected conditions(_filter: TFilter): (SQL | undefined)[] {
    return [];
  }

  override insertMany(rows: NewCharacter[]) {
    return super.insertMany(z.array(characterInsertSchema).parse(rows));
  }

  async idsByExternalId() {
    const rows = await this.db
      .select({ id: characters.id, externalId: characters.externalId })
      .from(characters)
      .where(eq(characters.game, this.game));
    return new Map(rows.map(({ id, externalId }) => [externalId, id]));
  }

  private buildWhere(filter: TFilter): SQL | undefined {
    return and(
      eq(characters.game, this.game),
      filter.name
        ? exists(
            this.db
              .select({ one: sql`1` })
              .from(characterTranslations)
              .where(
                and(
                  eq(characterTranslations.characterId, characters.id),
                  like(
                    characterTranslations.name,
                    `%${filter.name.replace(/[\\%_]/g, "\\$&")}%`,
                  ),
                ),
              ),
          )
        : undefined,
      ...this.conditions(filter),
    );
  }

  async search(query: unknown, language: Language, range: PageRange) {
    const where = this.buildWhere(this.filterSchema.parse(query));
    const localized = alias(characterTranslations, "localized");
    const fallback = alias(characterTranslations, "fallback");
    const [items, total] = await Promise.all([
      this.db
        .select({
          ...getTableColumns(characters),
          name: sql<string | null>`coalesce(${localized.name}, ${fallback.name})`,
        })
        .from(characters)
        .leftJoin(
          localized,
          and(
            eq(localized.characterId, characters.id),
            eq(localized.locale, language),
          ),
        )
        .leftJoin(
          fallback,
          and(
            eq(fallback.characterId, characters.id),
            eq(fallback.locale, localeSchema.options[0]),
          ),
        )
        .where(where)
        .orderBy(sql`${characters}.rowid`)
        .limit(range.limit)
        .offset(range.offset),
      this.count(where),
    ]);
    return { items, total };
  }
}
