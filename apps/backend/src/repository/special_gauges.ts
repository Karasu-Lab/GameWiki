import { eq } from "drizzle-orm";
import type { SpecialGaugeUpdate } from "../game";
import { specialGaugeDescriptions, specialGauges } from "../schema";
import { Repository } from "./base";

const blankToNull = (value: string) => (value.trim() === "" ? null : value);

export class SpecialGaugeRepository extends Repository<typeof specialGauges> {
  readonly table = specialGauges;

  async findByCharacter(characterId: string) {
    const [row] = await this.db
      .select({
        name: specialGauges.name,
        description: specialGaugeDescriptions.description,
      })
      .from(specialGauges)
      .leftJoin(
        specialGaugeDescriptions,
        eq(specialGaugeDescriptions.gaugeId, specialGauges.id),
      )
      .where(eq(specialGauges.characterId, characterId))
      .limit(1);
    return row ?? null;
  }

  async update(characterId: string, update: SpecialGaugeUpdate) {
    await this.db
      .insert(specialGauges)
      .values({ characterId })
      .onConflictDoNothing();
    const [gauge] = await this.db
      .select({ id: specialGauges.id })
      .from(specialGauges)
      .where(eq(specialGauges.characterId, characterId))
      .limit(1);
    const gaugeId = gauge!.id;
    if (update.name !== undefined) {
      await this.db
        .update(specialGauges)
        .set({ name: blankToNull(update.name) })
        .where(eq(specialGauges.id, gaugeId));
    }
    if (update.description !== undefined) {
      const description = blankToNull(update.description);
      if (description === null) {
        await this.db
          .delete(specialGaugeDescriptions)
          .where(eq(specialGaugeDescriptions.gaugeId, gaugeId));
      } else {
        await this.db
          .insert(specialGaugeDescriptions)
          .values({ gaugeId, description })
          .onConflictDoUpdate({
            target: specialGaugeDescriptions.gaugeId,
            set: { description },
          });
      }
    }
  }
}
