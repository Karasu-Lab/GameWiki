export interface ReactionResult {
  richTextId: string;
  conditional: boolean;
  ability: string | null;
}

export abstract class ReactionRepository {
  abstract readonly game: string;

  abstract readonly reactions: readonly {
    richTextId: string;
    ability?: string;
    combinations: readonly (readonly string[])[];
  }[];

  get richTextIds() {
    return this.reactions.map(({ richTextId }) => richTextId);
  }

  get abilityIds() {
    return [...new Set(this.reactions.flatMap(({ ability }) => ability ?? []))];
  }

  get abilityRichTextIds() {
    return this.reactions
      .filter(({ ability }) => ability !== undefined)
      .map(({ richTextId }) => richTextId);
  }

  abilityOf(richTextId: string) {
    return this.reactions.find((reaction) => reaction.richTextId === richTextId)
      ?.ability;
  }

  resolve(elements: readonly string[]): ReactionResult[] {
    const given = new Set(elements);
    return this.reactions
      .filter(({ combinations }) =>
        combinations.some(
          (combination) =>
            combination.length === given.size &&
            combination.every((element) => given.has(element)),
        ),
      )
      .map(({ richTextId, ability }) => ({
        richTextId,
        conditional: ability !== undefined,
        ability: ability ?? null,
      }));
  }
}
