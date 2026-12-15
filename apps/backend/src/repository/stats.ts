export abstract class StatRepository {
  abstract readonly game: string;

  abstract readonly statIds: readonly string[];

  has(statId: string) {
    return this.statIds.includes(statId);
  }
}
