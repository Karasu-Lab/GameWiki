import { characterTranslations } from "../schema";
import { Repository } from "./base";

export class CharacterTranslationRepository extends Repository<
  typeof characterTranslations
> {
  readonly table = characterTranslations;
}
