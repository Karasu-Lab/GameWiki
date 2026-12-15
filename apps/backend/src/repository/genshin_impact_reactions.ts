import { ReactionRepository } from "./reactions";

const swirlable = ["hydro", "cryo", "pyro", "electro"] as const;

export class GenshinImpactReactionRepository extends ReactionRepository {
  readonly game = "genshin-impact";

  readonly reactions = [
    {
      richTextId: "damage-vaporize",
      combinations: [["pyro", "hydro"]],
    },
    {
      richTextId: "damage-melt",
      combinations: [["cryo", "pyro"]],
    },
    {
      richTextId: "damage-swirl",
      combinations: swirlable.map((element) => ["anemo", element]),
    },
    {
      richTextId: "damage-crystallize",
      combinations: swirlable.map((element) => ["geo", element]),
    },
    {
      richTextId: "damage-bloom",
      combinations: [["dendro", "hydro"]],
    },
    {
      richTextId: "damage-burgeon",
      combinations: [["pyro", "dendro", "hydro"]],
    },
    {
      richTextId: "damage-hyperbloom",
      combinations: [["electro", "dendro", "hydro"]],
    },
    {
      richTextId: "damage-spread",
      combinations: [["dendro", "electro"]],
    },
    {
      richTextId: "damage-burning",
      combinations: [["dendro", "pyro"]],
    },
    {
      richTextId: "damage-frozen",
      combinations: [["hydro", "cryo"]],
    },
    {
      richTextId: "damage-lunar-bloom",
      ability: "damage-lunar",
      combinations: [["dendro", "hydro"]],
    },
    {
      richTextId: "damage-lunar-charged",
      ability: "damage-lunar",
      combinations: [["electro", "hydro"]],
    },
    {
      richTextId: "damage-lunar-crystallize",
      ability: "damage-lunar",
      combinations: [["geo", "hydro"]],
    },
    {
      richTextId: "damage-star-electro",
      ability: "damage-star-electro",
      combinations: [["cryo", "electro"]],
    },
  ];
}
