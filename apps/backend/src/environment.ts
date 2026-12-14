import { config } from "dotenv";
import { fileURLToPath } from "node:url";
import { z } from "zod";

config({
  path: fileURLToPath(new URL("../.env.development.local", import.meta.url)),
  quiet: true,
});

const environmentSchema = z.object({
  DATABASE_URL: z.url(),
  CDN_URL: z.url(),
  CDN_HOST: z.string().min(1),
  PORT: z.coerce.number().int().positive().default(3000),
  STUDIO_PORT: z.coerce.number().int().positive().default(4983),
});

export type Environment = z.infer<typeof environmentSchema>;

export const environment: Environment = environmentSchema.parse(process.env);
