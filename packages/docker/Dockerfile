FROM node@sha256:d1bc497dd8ceb2b022365a924f667bca16d1cfe64079911ede70f426a8346818
WORKDIR /app
RUN apt-get update \
  && apt-get install -y --no-install-recommends ca-certificates \
  && rm -rf /var/lib/apt/lists/*
RUN npm install wrangler@4.173.1
COPY wrangler.jsonc worker.ts ./
EXPOSE 8787
CMD ["npx", "wrangler", "dev", "--local", "--ip", "0.0.0.0", "--port", "8787", "--persist-to", "/data"]
