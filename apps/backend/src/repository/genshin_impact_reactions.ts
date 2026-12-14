import { ReactionRepository } from "./reactions";

export class GenshinImpactReactionRepository extends ReactionRepository {
  readonly game = "genshin-impact";

  readonly reactions = [
    {
      richTextId: "damage-lunar",
      conditional: true,
      combinations: [
        ["dendro", "hydro"],
        ["electro", "hydro"],
        ["geo", "hydro"],
      ],
    },
    {
      richTextId: "damage-star-electro",
      conditional: true,
      combinations: [["cryo", "electro"]],
    },
  ];
}
