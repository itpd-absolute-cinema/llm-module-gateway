FROM node:22-alpine AS build
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
# No environment-specific values here: the image is generic and is configured when the container starts.
RUN npm run build

FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html
# The nginx image runs every executable script in /docker-entrypoint.d/ before starting nginx.
COPY docker/40-runtime-config.sh /docker-entrypoint.d/40-runtime-config.sh
RUN chmod +x /docker-entrypoint.d/40-runtime-config.sh

HEALTHCHECK --interval=10s --timeout=3s \
  CMD wget -q -O /dev/null http://127.0.0.1/config.js || exit 1
