# Devices API

REST API for managing devices (`id`, `name`, `brand`, `state`, and creation timestamp), built with **Java 25** and **Spring Boot 4.2.1** using a migration-first persistence setup.

## Tech Stack
- **Language & Framework:** Java 25, Spring Boot 4.2.1
- **Persistence:** Spring Data JPA, Hibernate, PostgreSQL
- **Schema Migrations:** Liquibase
- **Build Tool:** Maven
- **API Docs & Ops:** SpringDoc OpenAPI (Swagger UI), Spring Boot Actuator
- **Containerization:** Multi-stage `Dockerfile`, `.dockerignore`, GitHub Codespaces (`.devcontainer/devcontainer.json`)

## Project Structure
- `com.oneglobal.devices` — application entry point and component scan root
- `com.oneglobal.devices.domain` — JPA entities and domain enums
- `src/main/resources/application.yaml` — application, JPA, and datasource configuration
- `src/main/resources/db/changelog/` — Liquibase master changelog and versioned migrations
- `Dockerfile` — multi-stage container build
- `.dockerignore` — build context exclusions (secrets, local env files, build artifacts)
- `.devcontainer/devcontainer.json` — Ubuntu 24.04 dev container with Docker-in-Docker and port `8080` forwarding

## Prerequisites
- Running PostgreSQL instance (local or hosted)
- `./mvnw` wrapper (or system Maven; Spring Boot 4.2 supports Maven 3.6.3+)

## Configuration & Running Locally
Set the database environment variables before starting the service:

- `DB_URL` — JDBC URL
- `DB_USERNAME` — database username
- `DB_PASSWORD` — database password

```bash
export DB_URL="jdbc:postgresql://localhost:5432/devices"
export DB_USERNAME="your-db-username"
export DB_PASSWORD="your-db-password"

./mvnw spring-boot:run
```
## Docker

Build the image from the repository root:
```
docker build -t devices-api:latest .
```
Run the container against your PostgreSQL database:
```
docker run --rm -p 8080:8080 \
  -e DB_URL="jdbc:postgresql://<host>:5432/<db>?sslmode=require" \
  -e DB_USERNAME="<username>" \
  -e DB_PASSWORD="<password>" \
  devices-api:latest
```

## Endpoints
- `POST /api/v1/devices` - Create a new device (201, 400)
- `GET /api/v1/devices` - List devices (supports optional filtering) (200)
- `GET /api/v1/devices/{id}` - Fetch a device by ID (200, 404)
- `PUT /api/v1/devices/{id}` - Fully update device fields or state (200, 400, 404, 409)
- `PATCH /api/v1/devices/{id}` - Partially update device fields or state (200, 400, 404, 409)
- `DELETE /api/v1/devices/{id}` - Delete a device (204, 404, 409)

409 happens if you try to delete or edit identity fields while it's `IN_USE`.

Detailed API documentation can be found at: http://localhost:8080/swagger-ui/index.html (Local environment)