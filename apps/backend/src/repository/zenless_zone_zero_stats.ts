import { StatRepository } from "./stats";

export class ZenlessZoneZeroStatRepository extends StatRepository {
  readonly game = "zenless-zone-zero";

  readonly statIds = [
    "hp",
    "attack",
    "defense",
    "crit-rate",
    "crit-damage",
    "impact",
    "anomaly-mastery",
    "anomaly-proficiency",
    "pen-ratio",
    "pen",
    "energy-regeneration",
    "attribute-damage-bonus",
  ] as const;
}
