import { S3Client } from "bun";

export interface StorageOptions {
  endpoint: string;
  bucket: string;
  accessKeyId: string;
  secretAccessKey: string;
}

export class R2Storage {
  private readonly client: S3Client;

  constructor(options: StorageOptions) {
    this.client = new S3Client(options);
  }

  async put(key: string, body: ArrayBuffer, type: string) {
    await this.client.file(key).write(body, { type });
  }

  async read(key: string) {
    const file = this.client.file(key);
    if (!(await file.exists())) {
      return null;
    }
    const { type } = await file.stat();
    return { body: file.stream(), type };
  }
}
