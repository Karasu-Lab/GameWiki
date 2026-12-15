import { StatRepository } from "./stats";

export class GenshinImpactStatRepository extends StatRepository {
  readonly game = "genshin-impact";

  readonly statIds = [
    "hp",
    "attack",
    "defense",
    "elemental-mastery",
    "energy-recharge",
    "crit-rate",
    "crit-damage",
    "elemental-damage-bonus",
  ] as const;
}
