import type { Language } from "../../language";
import type { NewCharacter } from "../../schema";

export interface SourceTranslation {
  externalId: string;
  locale: Language;
  name: string;
}

export interface SourceCharacters {
  characters: NewCharacter[];
  translations: SourceTranslation[];
}

export abstract class CharacterSource {
  abstract readonly game: string;
  abstract parseSnapshots(
    snapshots: Partial<Record<Language, unknown>>,
    details: Record<string, unknown>,
  ): SourceCharacters;
}
