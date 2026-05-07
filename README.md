# AgroTech: Trazabilidad de Cultivos con Blockchain

Proyecto fullstack para parcial practico con backend en Spring Boot 3 + Java 21 + Maven y frontend en Angular 21.

## Estructura

```text
agrotech-trazabilidad-blockchain/
  backend/
    agrotech-api/
    Dockerfile
  frontend/
    agrotech-web/
  docker-compose.yml
  Dockerfile
  README.md
```

## Funcionalidades

- Autenticacion JWT con login y registro.
- CRUD completo de fincas.
- CRUD completo de cultivos.
- CRUD completo de lotes.
- Registro de eventos de trazabilidad por lote.
- Blockchain simulada con bloques encadenados y validacion de integridad.
- Swagger/OpenAPI habilitado.

## Tecnologias

### Backend

- Spring Boot 3.5.14
- Java 21
- Maven Wrapper
- Spring Web
- Spring Security
- JWT (`jjwt`)
- Spring Data JPA
- PostgreSQL
- Cloud SQL Java Connector para PostgreSQL
- Lombok
- Validation
- springdoc OpenAPI / Swagger

### Frontend

- Angular 21
- Standalone components
- Reactive Forms
- Routing
- Guards
- HTTP Interceptor para JWT

## Requisitos previos

- Docker Desktop para levantar PostgreSQL y backend con Compose.
- Node.js `20.19+`, `22.12+` o `24+` para Angular 21.
- Angular CLI 21 instalado globalmente o `npx @angular/cli@21`.
- Google Cloud SDK si vas a desplegar en Cloud Run.

## Ejecucion local

### 1. Levantar backend y base de datos

```bash
docker compose up --build
```

### 2. Levantar frontend

```bash
cd frontend/agrotech-web
npm install
npm start
```

El frontend usa `proxy.conf.json`, asi que todas las llamadas a `/api` se redirigen al backend local en `http://localhost:8080`.

## URLs locales

- Backend: `http://localhost:8080`
- Frontend: `http://localhost:4200`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/api-docs`

## Credenciales iniciales

El backend crea un administrador automaticamente al iniciar:

- Email: `admin@agrotech.com`
- Password: `Admin123*`

Tambien puedes registrar usuarios normales desde `/register`.

## Endpoints principales

### Auth

- `POST /api/auth/register`
- `POST /api/auth/login`

### Gestion de fincas

- `GET /api/fincas`
- `GET /api/fincas/{id}`
- `POST /api/fincas`
- `PUT /api/fincas/{id}`
- `DELETE /api/fincas/{id}`

### Gestion de cultivos

- `GET /api/cultivos`
- `GET /api/cultivos/{id}`
- `POST /api/cultivos`
- `PUT /api/cultivos/{id}`
- `DELETE /api/cultivos/{id}`

### Gestion de lotes

- `GET /api/lotes`
- `GET /api/lotes/{id}`
- `POST /api/lotes`
- `PUT /api/lotes/{id}`
- `DELETE /api/lotes/{id}`

### Trazabilidad

- `POST /api/trazabilidad/evento`
- `GET /api/trazabilidad/lote/{loteId}`

### Blockchain

- `GET /api/blockchain`
- `GET /api/blockchain/validar`

## Flujo de prueba sugerido

### 1. Registrar usuario o ingresar con admin

Desde la pantalla `/register` crea un usuario, o ingresa con el admin sembrado.

### 2. Crear una finca

Ejemplo:

- Nombre: `Finca El Mirador`
- Ubicacion: `Rionegro, Antioquia`
- Propietario: `Carlos Mendoza`

### 3. Crear un cultivo

Ejemplo:

- Nombre: `Tomate Cherry`
- Tipo: `Hortaliza`
- Fecha de siembra: `2026-04-20`
- Estado: `Activo`
- Finca: `Finca El Mirador`

### 4. Crear un lote

Ejemplo:

- Codigo: `LT-001`
- Area: `2.50`
- Fecha de creacion: `2026-05-01`
- Estado: `En produccion`
- Cultivo: `Tomate Cherry`

### 5. Registrar un evento de trazabilidad

En `/trazabilidad/:loteId` registra por ejemplo:

- Tipo de evento: `Riego`
- Responsable: `Laura Perez`
- Descripcion: `Se realizo riego por goteo y control de humedad.`

Ese evento genera automaticamente un bloque nuevo.

### 6. Validar blockchain

En `/blockchain` presiona `Validar cadena` o consulta:

```bash
GET http://localhost:8080/api/blockchain/validar
```

La respuesta debe indicar que la cadena es valida mientras no exista manipulacion de bloques.

## Despliegue en Google Cloud Run

El proyecto queda preparado para desplegarse como un solo servicio de Cloud Run:

- Angular se compila dentro del contenedor.
- Spring Boot sirve el frontend y la API bajo el mismo dominio.
- El contenedor escucha el puerto que Cloud Run inyecta en `PORT`.
- Si defines `CLOUD_SQL_INSTANCE`, el backend usa el conector Java de Cloud SQL para PostgreSQL.

### 1. Crear Artifact Registry

```bash
gcloud artifacts repositories create agrotech \
  --repository-format=docker \
  --location=REGION
```

### 2. Crear Cloud SQL for PostgreSQL

Crea una instancia y una base de datos, por ejemplo:

- Instancia: `agrotech-postgres`
- Base de datos: `agrotechdb`
- Usuario: `agrotech`

Obtén el `INSTANCE_CONNECTION_NAME` con formato:

```text
PROJECT_ID:REGION:INSTANCE_NAME
```

### 3. Construir la imagen

```bash
gcloud builds submit --tag REGION-docker.pkg.dev/PROJECT_ID/agrotech/agrotech-app
```

### 4. Desplegar en Cloud Run

En Windows PowerShell:

```powershell
gcloud run deploy agrotech-app `
  --image REGION-docker.pkg.dev/PROJECT_ID/agrotech/agrotech-app `
  --region REGION `
  --platform managed `
  --allow-unauthenticated `
  --add-cloudsql-instances PROJECT_ID:REGION:agrotech-postgres `
  --set-env-vars DB_USERNAME=agrotech,DB_PASSWORD=TU_PASSWORD,DB_NAME=agrotechdb,CLOUD_SQL_INSTANCE=PROJECT_ID:REGION:agrotech-postgres,CLOUD_SQL_UNIX_SOCKET_PATH=/cloudsql/PROJECT_ID:REGION:agrotech-postgres,JWT_SECRET=TU_SECRET_LARGO_Y_SEGURO,ADMIN_NAME=Administrador AgroTech,ADMIN_EMAIL=admin@agrotech.com,ADMIN_PASSWORD=Admin123*
```

### 5. Permisos requeridos

La cuenta de servicio usada por Cloud Run debe tener al menos:

- `roles/cloudsql.client`

### 6. Variables relevantes

- `PORT`
- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `DB_NAME`
- `CLOUD_SQL_INSTANCE`
- `CLOUD_SQL_UNIX_SOCKET_PATH`
- `CLOUD_SQL_IP_TYPES`
- `DB_POOL_MAX_SIZE`
- `DB_CONNECTION_TIMEOUT_MS`
- `JWT_SECRET`
- `JWT_EXPIRATION_MS`
- `ADMIN_NAME`
- `ADMIN_EMAIL`
- `ADMIN_PASSWORD`

### 7. Recomendaciones para produccion

- Mover `DB_PASSWORD`, `JWT_SECRET` y `ADMIN_PASSWORD` a Secret Manager.
- Mantener Cloud Run y Cloud SQL en la misma region.
- Ajustar `DB_POOL_MAX_SIZE` si aumentas la concurrencia o el maximo de instancias.
- Usar una password distinta para el admin sembrado o desactivar ese seeding en produccion.

## Validaciones realizadas

- Backend:

```bash
cd backend/agrotech-api
./mvnw test
```

- Frontend:

```bash
cd frontend/agrotech-web
npm run build
```

## Notas

- El frontend consume la API por ruta relativa: `/api`.
- En desarrollo, Angular reenvia `/api` al backend local con `proxy.conf.json`.
- El backend usa variables de entorno para base de datos, JWT y CORS.
- La blockchain es simulada: cada evento crea un bloque con `indice`, `timestamp`, `data`, `previousHash` y `hash` SHA-256.
