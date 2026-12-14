import { z } from "zod";

export const urlSchema = z.url().transform((value) => new URL(value).href);
