import { inArray, sql } from "drizzle-orm";
import { images, type ImageKind } from "../schema";
import { Repository } from "./base";

export class ImageRepository extends Repository<typeof images> {
  readonly table = images;

  protected override conflictUpdate() {
    return {
      target: [images.characterId, images.kind],
      set: {
        sourceUrl: sql`excluded.source_url`,
        hash: sql`excluded.hash`,
        contentType: sql`excluded.content_type`,
        size: sql`excluded.size`,
      },
    };
  }

  async findByCharacterIds(characterIds: string[]) {
    const found = new Map<
      `${string}:${ImageKind}`,
      { sourceUrl: string; hash: string }
    >();
    for (
      let start = 0;
      start < characterIds.length;
      start += this.maxBoundParameters
    ) {
      const rows = await this.db
        .select({
          characterId: images.characterId,
          kind: images.kind,
          sourceUrl: images.sourceUrl,
          hash: images.hash,
        })
        .from(images)
        .where(
          inArray(
            images.characterId,
            characterIds.slice(start, start + this.maxBoundParameters),
          ),
        );
      for (const { characterId, kind, ...image } of rows) {
        found.set(`${characterId}:${kind}`, image);
      }
    }
    return found;
  }
}
