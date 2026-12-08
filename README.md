# Tienda: Spring Boot + Vue + PostgreSQL + Docker

Tablas: `clientes`, `productos`, `pedidos` (cada pedido referencia un cliente y un producto).

## Ejecutar con Docker

    docker compose up --build

Abrir http://localhost:8081

Para usar otra clave de base de datos, copia `.env.example` a `.env` **antes del primer arranque**.

## Subir a GitHub

Crea un repositorio vacío llamado `tienda-app` y ejecuta (cambia TU_USUARIO):

    git init -b main
    git add .
    git commit -m "Proyecto inicial"
    git remote add origin https://github.com/TU_USUARIO/tienda-app.git
    git push -u origin main

Cada push a `main` publica las dos imágenes en GitHub Container Registry (ver pestaña **Actions**).

## Usar las imágenes publicadas

En un servidor con Docker, dentro de este repositorio (TU_USUARIO en minúsculas):

    export GHCR_USER=TU_USUARIO
    docker compose pull
    docker compose up -d --no-build

Las imágenes son privadas al inicio: haz `docker login ghcr.io` con un token con permiso
`read:packages`, o cambia su visibilidad a pública.

> GitHub guarda el código y las imágenes, pero no ejecuta la aplicación. Para tenerla en línea
> necesitas un servidor o servicio que corra contenedores.

## Desarrollo sin Docker

Requiere Java 21, Maven, Node 22 y PostgreSQL (base, usuario y clave `tienda`).

    cd backend && mvn spring-boot:run
    cd frontend && npm install && npm run dev

## API

| Método | Ruta | Cuerpo |
|---|---|---|
| GET, POST | `/api/clientes` | `{"nombre","email"}` |
| GET, POST | `/api/productos` | `{"nombre","precio"}` |
| GET, POST | `/api/pedidos` | `{"clienteId","productoId","cantidad"}` |
| PUT, DELETE | `/api/{recurso}/{id}` | igual que POST (PUT) |

Es un ejemplo para aprender: no tiene autenticación.
