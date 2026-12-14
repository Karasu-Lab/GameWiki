import { Elysia } from "elysia";
import { z } from "zod";

export const paginationQuerySchema = z.object({
  page: z.coerce.number().int().positive().default(1),
  page_size: z.coerce.number().int().positive().max(100).default(20),
});

export type PaginationQuery = z.infer<typeof paginationQuerySchema>;

export interface Paginated<T> {
  items: T[];
  page: number;
  page_size: number;
  total: number;
  total_pages: number;
}

export const pagination = new Elysia({ name: "pagination" })
  .decorate(
    "paginated",
    <T>(
      items: T[],
      total: number,
      query: Pick<PaginationQuery, "page" | "page_size">,
    ): Paginated<T> => ({
      items,
      page: query.page,
      page_size: query.page_size,
      total,
      total_pages: Math.ceil(total / query.page_size),
    }),
  )
  .macro({
    paginate: {
      resolve({ query }) {
        const { page, page_size } = paginationQuerySchema.parse(query);
        return {
          pagination: {
            page,
            page_size,
            limit: page_size,
            offset: (page - 1) * page_size,
          },
        };
      },
    },
  });
