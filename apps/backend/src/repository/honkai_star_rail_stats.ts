import { StatRepository } from "./stats";

export class HonkaiStarRailStatRepository extends StatRepository {
  readonly game = "honkai-star-rail";

  readonly statIds = [
    "hp",
    "attack",
    "defense",
    "speed",
    "crit-rate",
    "crit-damage",
    "attribute-damage-bonus",
    "break-effect",
    "elation",
    "outgoing-healing",
    "energy-regeneration-rate",
    "effect-hit-rate",
    "effect-resistance",
  ] as const;
}
