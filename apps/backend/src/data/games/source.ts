import type { CharacterLevelRange, CharacterRarity } from "../../game";
import type { Language } from "../../language";
import type { NewCharacter } from "../../schema";

export interface SourceTranslation {
  externalId: string;
  locale: Language;
  name: string;
}

export interface SourceCharacter extends Omit<NewCharacter, "attributeId"> {
  attribute: string | null;
}

export interface SourceCharacters {
  characters: SourceCharacter[];
  translations: SourceTranslation[];
}

export interface SourceStatus {
  externalId: string;
}

export abstract class CharacterSource {
  abstract readonly game: string;
  abstract readonly characterLevels: CharacterLevelRange;
  abstract readonly rarities: readonly CharacterRarity[];
  abstract parseSnapshots(
    snapshots: Partial<Record<Language, unknown>>,
    details: Record<string, unknown>,
  ): SourceCharacters;

  parseStatuses(_snapshot: unknown): SourceStatus[] {
    return [];
  }
}
