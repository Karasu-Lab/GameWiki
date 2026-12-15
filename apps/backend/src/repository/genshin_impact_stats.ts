import { StatRepository } from "./stats";

export class GenshinImpactStatRepository extends StatRepository {
  readonly game = "genshin-impact";

  readonly statIds = [
    "hp",
    "attack",
    "defense",
    "elemental-mastery",
    "crit-rate",
    "crit-damage",
    "elemental-damage-bonus",
  ];
}
