FROM node:24-alpine AS build

WORKDIR /app

COPY package*.json ./

RUN npm install -g npm@11.13.0 && npm ci

COPY . .

RUN npm test -- --watch=false

RUN npm run build

#stage 2 serve using reverse proxy (nginx)

FROM nginx:alpine

COPY --from=build /app/dist/frontend/browser /usr/share/nginx/html

COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
