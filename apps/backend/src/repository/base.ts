import { count, getTableColumns, type SQL } from "drizzle-orm";
import type { SQLiteColumn, SQLiteTable } from "drizzle-orm/sqlite-core";
import { database } from "../database";

export interface PageRange {
  limit: number;
  offset: number;
}

export abstract class Repository<TTable extends SQLiteTable> {
  abstract readonly table: TTable;

  protected readonly maxBoundParameters: number = 100;
  protected readonly db = database;

  async count(where?: SQL): Promise<number> {
    const [row] = await this.db
      .select({ value: count() })
      .from(this.table)
      .where(where);
    return row?.value ?? 0;
  }

  async findPage(
    where: SQL | undefined,
    { limit, offset }: PageRange,
    orderBy: SQL[] = [],
  ): Promise<TTable["$inferSelect"][]> {
    return this.db
      .select()
      .from(this.table)
      .where(where)
      .orderBy(...orderBy)
      .limit(limit)
      .offset(offset) as unknown as Promise<TTable["$inferSelect"][]>;
  }

  async insertMany(rows: TTable["$inferInsert"][]): Promise<void> {
    const columnCount = Object.keys(getTableColumns(this.table)).length;
    const chunkSize = Math.max(
      1,
      Math.floor(this.maxBoundParameters / columnCount),
    );
    const conflict = this.conflictUpdate();
    for (let start = 0; start < rows.length; start += chunkSize) {
      const insert = this.db
        .insert(this.table)
        .values(rows.slice(start, start + chunkSize));
      await (conflict
        ? insert.onConflictDoUpdate(conflict as never)
        : insert.onConflictDoNothing());
    }
  }

  protected conflictUpdate():
    { target: SQLiteColumn[]; set: Record<string, SQL> } | undefined {
    return undefined;
  }
}
