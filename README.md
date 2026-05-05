# AgroTech: Trazabilidad de Cultivos con Blockchain

Proyecto fullstack para parcial práctico con backend en Spring Boot 3 + Java 21 + Maven y frontend en Angular 21.

## Estructura

```text
agrotech-trazabilidad-blockchain/
  backend/
    agrotech-api/
    Dockerfile
  frontend/
    agrotech-web/
  docker-compose.yml
  README.md
```

## Funcionalidades

- Autenticación JWT con login y registro.
- CRUD completo de fincas.
- CRUD completo de cultivos.
- CRUD completo de lotes.
- Registro de eventos de trazabilidad por lote.
- Blockchain simulada con bloques encadenados y validación de integridad.
- Swagger/OpenAPI habilitado.

## Tecnologías

### Backend

- Spring Boot 3.5.14
- Java 21
- Maven Wrapper
- Spring Web
- Spring Security
- JWT (`jjwt`)
- Spring Data JPA
- PostgreSQL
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

- Docker Desktop encendido para levantar PostgreSQL y backend con Compose.
- Node.js `20.19+`, `22.12+` o `24+` para Angular 21.
  - Angular 21 no funciona con Node 18.
- Angular CLI 21 instalado globalmente o usar `npx @angular/cli@21`.

## Ejecución

### 1. Levantar backend y base de datos

```bash
docker compose up --build
```

### 2. Levantar frontend

```bash
cd frontend/agrotech-web
npm install
ng serve
```

## URLs

- Backend: `http://localhost:8080`
- Frontend: `http://localhost:4200`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/api-docs`

## Credenciales iniciales

El backend crea un administrador automáticamente al iniciar:

- Email: `admin@agrotech.com`
- Password: `Admin123*`

También puedes registrar usuarios normales desde `/register`.

## Endpoints principales

### Auth

- `POST /api/auth/register`
- `POST /api/auth/login`

### Gestión de fincas

- `GET /api/fincas`
- `GET /api/fincas/{id}`
- `POST /api/fincas`
- `PUT /api/fincas/{id}`
- `DELETE /api/fincas/{id}`

### Gestión de cultivos

- `GET /api/cultivos`
- `GET /api/cultivos/{id}`
- `POST /api/cultivos`
- `PUT /api/cultivos/{id}`
- `DELETE /api/cultivos/{id}`

### Gestión de lotes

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
- Ubicación: `Rionegro, Antioquia`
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

- Código: `LT-001`
- Área: `2.50`
- Fecha de creación: `2026-05-01`
- Estado: `En producción`
- Cultivo: `Tomate Cherry`

### 5. Registrar un evento de trazabilidad

En `/trazabilidad/:loteId` registra por ejemplo:

- Tipo de evento: `Riego`
- Responsable: `Laura Pérez`
- Descripción: `Se realizó riego por goteo y control de humedad.`

Ese evento genera automáticamente un bloque nuevo.

### 6. Validar blockchain

En `/blockchain` presiona `Validar cadena` o consulta:

```bash
GET http://localhost:8080/api/blockchain/validar
```

La respuesta debe indicar que la cadena es válida mientras no exista manipulación de bloques.

## Validaciones realizadas

- Backend validado con:

```bash
cd backend/agrotech-api
./mvnw test
```

- Frontend validado con build de Angular 21 sobre Node 24.

## Notas

- El frontend consume el backend en `http://localhost:8080/api`.
- El backend usa variables de entorno para base de datos, JWT y CORS.
- La blockchain es simulada: cada evento crea un bloque con `indice`, `timestamp`, `data`, `previousHash` y `hash` SHA-256.
