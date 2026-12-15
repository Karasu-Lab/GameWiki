import type { StatId } from "../game";

export abstract class StatRepository {
  abstract readonly game: string;

  abstract readonly statIds: readonly StatId[];

  has(statId: string) {
    return (this.statIds as readonly string[]).includes(statId);
  }
}
