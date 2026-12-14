import type { CdnClient } from "./cdn";
import type { CharacterRepository } from "./repository/characters";
import type { ImageRepository } from "./repository/images";
import type { ImageKind } from "./schema";

export interface ImageOwner {
  id: string;
  game: string;
  iconUrl: string | null;
  thumbnailUrl: string | null;
}

interface ImageTarget {
  characterId: string;
  kind: ImageKind;
  sourceUrl: string;
  cached: { sourceUrl: string; hash: string } | undefined;
}

export class ImagePipeline {
  private static readonly fields = [
    ["icon", "iconUrl"],
    ["thumbnail", "thumbnailUrl"],
  ] as const;
  private static readonly maxImageBytes = 10 * 1024 * 1024;

  private readonly pending = new Set<string>();

  constructor(
    private readonly repository: ImageRepository,
    private readonly cdn: CdnClient,
    private readonly characterRepositories: CharacterRepository[],
  ) {}

  async replace<T extends ImageOwner>(items: T[]): Promise<T[]> {
    const cached = await this.repository.findByCharacterIds(
      items.map(({ id }) => id),
    );
    return items.map((item) => {
      const replaced = { ...item };
      for (const [kind, field] of ImagePipeline.fields) {
        const sourceUrl = item[field];
        if (!sourceUrl || !this.isAllowed(item.game, sourceUrl)) {
          continue;
        }
        const target: ImageTarget = {
          characterId: item.id,
          kind,
          sourceUrl,
          cached: cached.get(`${item.id}:${kind}`),
        };
        if (target.cached?.sourceUrl === sourceUrl) {
          replaced[field] = this.cdn.publicUrl(
            `/characters/${item.id}/${kind}`,
          ) as T[typeof field];
        } else {
          this.cacheInBackground(target);
        }
      }
      return replaced;
    });
  }

  private isAllowed(game: string, url: string) {
    const hosts = this.characterRepositories.find(
      (repository) => repository.game === game,
    )?.imageHosts;
    try {
      const { protocol, hostname } = new URL(url);
      return (
        (protocol === "https:" || protocol === "http:") &&
        (hosts?.includes(hostname) ?? false)
      );
    } catch {
      return false;
    }
  }

  private cacheInBackground(target: ImageTarget) {
    const key = `${target.characterId}:${target.kind}`;
    if (this.pending.has(key)) {
      return;
    }
    this.pending.add(key);
    this.cache(target)
      .catch((error) =>
        console.error("image cache failed", target.sourceUrl, error),
      )
      .finally(() => this.pending.delete(key));
  }

  private async cache({ characterId, kind, sourceUrl, cached }: ImageTarget) {
    const response = await fetch(sourceUrl);
    if (!response.ok) {
      throw new Error(`fetch failed: ${response.status}`);
    }
    const contentType =
      response.headers.get("content-type")?.split(";")[0]?.trim() ?? "";
    if (!contentType.startsWith("image/")) {
      throw new Error(`not an image: ${contentType}`);
    }
    const body = await response.arrayBuffer();
    if (body.byteLength > ImagePipeline.maxImageBytes) {
      throw new Error(`image too large: ${body.byteLength}`);
    }
    const hash = new Bun.CryptoHasher("sha256").update(body).digest("hex");
    if (cached?.hash !== hash) {
      await this.cdn.put(
        `/characters/${characterId}/${kind}`,
        body,
        contentType,
      );
    }
    await this.repository.insertMany([
      {
        characterId,
        kind,
        sourceUrl,
        hash,
        contentType,
        size: body.byteLength,
      },
    ]);
  }
}
