export class CdnClient {
  constructor(
    private readonly url: string,
    private readonly host: string,
  ) {}

  async put(path: string, body: ArrayBuffer, contentType: string) {
    const response = await fetch(new URL(path, this.url), {
      method: "PUT",
      headers: { "content-type": contentType },
      body,
    });
    if (!response.ok) {
      throw new Error(
        `CDN request failed: ${response.status} ${await response.text()}`,
      );
    }
  }

  publicUrl(path: string) {
    return `https://${this.host}${path}`;
  }
}
