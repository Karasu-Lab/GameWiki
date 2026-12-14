import { sql } from "drizzle-orm";
import type { Language } from "../language";
import { characterTranslations } from "../schema";
import { Repository } from "./base";

export class CharacterTranslationRepository extends Repository<
  typeof characterTranslations
> {
  readonly table = characterTranslations;

  async upsertName(characterId: string, locale: Language, name: string) {
    await this.db
      .insert(characterTranslations)
      .values({ characterId, locale, name })
      .onConflictDoUpdate({
        target: [
          characterTranslations.characterId,
          characterTranslations.locale,
        ],
        set: { name: sql`excluded.name` },
      });
  }
}
