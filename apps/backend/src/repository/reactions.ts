export interface ReactionResult {
  richTextId: string;
  conditional: boolean;
}

export abstract class ReactionRepository {
  abstract readonly game: string;

  abstract readonly reactions: readonly {
    richTextId: string;
    conditional: boolean;
    combinations: readonly (readonly string[])[];
  }[];

  get richTextIds() {
    return this.reactions.map(({ richTextId }) => richTextId);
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
      .map(({ richTextId, conditional }) => ({ richTextId, conditional }));
  }
}
