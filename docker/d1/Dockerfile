FROM node:lts-slim
WORKDIR /app
RUN npm install wrangler
COPY wrangler.jsonc worker.ts ./
EXPOSE 8787
CMD ["npx", "wrangler", "dev", "--local", "--ip", "0.0.0.0", "--port", "8787", "--persist-to", "/data"]
