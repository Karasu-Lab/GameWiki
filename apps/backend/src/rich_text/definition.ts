import type { z } from "zod";
import type { ReactionRepository } from "../repository/reactions";

export interface RichTextContext {
  game: string;
  attributeKeys: ReadonlyMap<string, string>;
  reactions: ReactionRepository | undefined;
  enabledReactions: ReadonlySet<string> | undefined;
}

export interface SegmentBase {
  type: string;
}

export abstract class RichTextDefinition<TSegment extends SegmentBase> {
  abstract readonly type: TSegment["type"];

  abstract readonly richTextIds: readonly string[];

  abstract readonly schema: z.ZodType<TSegment>;

  isInvalid(
    _segment: TSegment,
    _index: number,
    _segments: readonly SegmentBase[],
    _context: RichTextContext,
  ): boolean {
    return false;
  }
}
