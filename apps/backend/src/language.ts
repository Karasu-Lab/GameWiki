import { Elysia } from "elysia";
import { z } from "zod";

export const localeSchema = z.enum(["en-us", "ja-jp"]);

export type Language = z.infer<typeof localeSchema>;

export const languageSchema = z
  .string()
  .transform((tag) => {
    const normalized = tag.toLowerCase().replace("_", "-");
    const [group] = normalized.split("-");
    return (
      localeSchema.options.find((locale) => locale === normalized) ??
      localeSchema.options.find((locale) => locale.split("-")[0] === group) ??
      tag
    );
  })
  .pipe(localeSchema);

export const languageQuerySchema = z.object({
  lang: languageSchema.optional(),
});

const fromAcceptLanguage = (header: string | undefined) =>
  (header ?? "")
    .split(",")
    .map((part) => {
      const [tag = "", ...params] = part.trim().split(";");
      const quality = params
        .map((param) => param.trim())
        .find((param) => param.startsWith("q="));
      return { tag, quality: quality ? Number(quality.slice(2)) : 1 };
    })
    .filter(({ quality }) => quality > 0)
    .sort((a, b) => b.quality - a.quality)
    .map(({ tag }) => languageSchema.safeParse(tag).data)
    .find((language) => language !== undefined);

export const language = new Elysia({ name: "language" }).resolve(
  { as: "scoped" },
  ({ query, headers }) => ({
    language:
      languageSchema.safeParse(query.lang).data ??
      fromAcceptLanguage(headers["accept-language"]) ??
      localeSchema.options[0],
  }),
);
