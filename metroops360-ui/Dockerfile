# Multi-stage Dockerfile for MetroOps360 Angular Frontend
FROM node:22-alpine AS build
WORKDIR /app

COPY package*.json ./
RUN npm ci

COPY . .
RUN npm run build -- --configuration production

# Serve with NGINX
FROM nginx:alpine
COPY --from=build /app/dist/metroops360-ui/browser /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
