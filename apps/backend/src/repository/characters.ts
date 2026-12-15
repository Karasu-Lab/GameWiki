import {
  and,
  eq,
  exists,
  getTableColumns,
  inArray,
  like,
  sql,
  type SQL,
} from "drizzle-orm";
import { alias } from "drizzle-orm/sqlite-core";
import { createInsertSchema } from "drizzle-zod";
import { z } from "zod";
import type { SourceStatus } from "../data/games/source";
import type {
  CharacterStatus,
  CharacterStatusUpdate,
  CharacterUpdate,
  SkillCategories,
} from "../game";
import { localeSchema, type Language } from "../language";
import {
  attributes,
  characters,
  characterTranslations,
  type NewCharacter,
} from "../schema";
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

  readonly imageHosts: readonly string[] = [];

  protected conditions(_filter: TFilter): (SQL | undefined)[] {
    return [];
  }

  protected byAttribute(key: string | undefined): SQL | undefined {
    return key
      ? inArray(
          characters.attributeId,
          this.db
            .select({ id: attributes.id })
            .from(attributes)
            .where(
              and(eq(attributes.game, this.game), eq(attributes.key, key)),
            ),
        )
      : undefined;
  }

  protected override conflictUpdate() {
    return {
      target: [characters.game, characters.externalId],
      set: {
        attributeId: sql`excluded.attribute_id`,
        weaponType: sql`excluded.weapon_type`,
        affiliation: sql`excluded.affiliation`,
        rarity: sql`excluded.rarity`,
        iconUrl: sql`excluded.icon_url`,
        thumbnailUrl: sql`excluded.thumbnail_url`,
      },
    };
  }

  override insertMany(rows: NewCharacter[]) {
    return super.insertMany(z.array(characterInsertSchema).parse(rows));
  }

  async insertStatuses(
    _rows: SourceStatus[],
    _ids: Map<string, string>,
  ): Promise<void> {}

  async findStatus(_characterId: string): Promise<CharacterStatus | null> {
    return null;
  }

  readonly skillCategories: SkillCategories = { skill: null, upperSkill: null };

  readonly supportsReactions: boolean = false;

  async findReactions(_characterId: string): Promise<string[] | null> {
    return null;
  }

  async updateReactions(
    _characterId: string,
    _richTextIds: readonly string[],
  ): Promise<void> {}

  readonly supportsStatus: boolean = false;

  async updateStatus(
    _characterId: string,
    _update: CharacterStatusUpdate,
  ): Promise<void> {}

  async updateSkills({
    id,
    skill,
    upperSkill,
  }: Pick<CharacterUpdate, "skill" | "upperSkill"> & { id: string }) {
    const blankToNull = (value: string) => (value.trim() === "" ? null : value);
    const set = {
      ...(skill?.name === undefined
        ? {}
        : { skillName: blankToNull(skill.name) }),
      ...(skill?.description === undefined
        ? {}
        : { skillDescription: blankToNull(skill.description) }),
      ...(upperSkill?.name === undefined
        ? {}
        : { upperSkillName: blankToNull(upperSkill.name) }),
      ...(upperSkill?.description === undefined
        ? {}
        : { upperSkillDescription: blankToNull(upperSkill.description) }),
    };
    if (Object.keys(set).length === 0) {
      return;
    }
    await this.db.update(characters).set(set).where(eq(characters.id, id));
  }

  async updateThumbnail(
    characterId: string,
    thumbnail: NonNullable<CharacterUpdate["thumbnail"]>,
  ) {
    const set = {
      ...(thumbnail.offsetX === undefined
        ? {}
        : { thumbnailOffsetX: thumbnail.offsetX }),
      ...(thumbnail.offsetY === undefined
        ? {}
        : { thumbnailOffsetY: thumbnail.offsetY }),
      ...(thumbnail.scale === undefined
        ? {}
        : { thumbnailScale: thumbnail.scale }),
    };
    if (Object.keys(set).length === 0) {
      return;
    }
    await this.db
      .update(characters)
      .set(set)
      .where(eq(characters.id, characterId));
  }

  async idsByExternalId() {
    const rows = await this.db
      .select({ id: characters.id, externalId: characters.externalId })
      .from(characters)
      .where(eq(characters.game, this.game));
    return new Map(rows.map(({ id, externalId }) => [externalId, id]));
  }

  private buildWhere(filter: TFilter, allGames: boolean): SQL | undefined {
    return and(
      allGames ? undefined : eq(characters.game, this.game),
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
      ...(allGames ? [] : this.conditions(filter)),
    );
  }

  async search(
    query: unknown,
    language: Language,
    range: PageRange,
    allGames = false,
  ) {
    const where = this.buildWhere(
      allGames
        ? (characterFilterSchema.parse(query) as TFilter)
        : this.filterSchema.parse(query),
      allGames,
    );
    const [items, total] = await Promise.all([
      this.localizedSelect(language)
        .where(where)
        .orderBy(sql`${characters}.rowid`)
        .limit(range.limit)
        .offset(range.offset),
      this.count(where),
    ]);
    return { items, total };
  }

  async findById(id: string, language: Language) {
    const [item] = await this.localizedSelect(language)
      .where(eq(characters.id, id))
      .limit(1);
    return item ?? null;
  }

  private localizedSelect(language: Language) {
    const localized = alias(characterTranslations, "localized");
    const fallback = alias(characterTranslations, "fallback");
    return this.db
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
      );
  }
}
