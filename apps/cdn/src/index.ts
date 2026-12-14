import { Elysia } from "elysia";
import { environment } from "./environment";
import { characters } from "./routes/characters";
import { R2Storage } from "./storage";

const storage = new R2Storage({
  endpoint: environment.R2_ENDPOINT,
  bucket: environment.R2_BUCKET,
  accessKeyId: environment.R2_ACCESS_KEY_ID,
  secretAccessKey: environment.R2_SECRET_ACCESS_KEY,
});

const app = new Elysia().use(characters(storage)).listen(environment.PORT);

console.log(`Listening on ${app.server?.url}`);
