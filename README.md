# Devices API

REST API for managing devices (`id`, `name`, `brand`, `state`, and creation timestamp), built with **Java 25** and **Spring Boot 4.2.1** using a migration-first persistence setup.

## Tech Stack
- **Language & Framework:** Java 25, Spring Boot 4.2.1
- **Persistence:** Spring Data JPA, Hibernate, PostgreSQL
- **Schema Migrations:** Liquibase
- **Build Tool:** Maven

## Project Structure
- `com.oneglobal.devices` — application entry point and component scan root
- `com.oneglobal.devices.domain` — JPA entities and domain enums
- `src/main/resources/application.yaml` — application, JPA, and datasource configuration
- `src/main/resources/db/changelog/` — Liquibase master changelog and versioned migrations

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