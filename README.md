# ExpenseTracker

A full-stack personal finance management application.

## Planned stack
- Java 21, Spring Boot, Spring Data JPA, Spring Security
- MySQL 8
- HTML, CSS, JavaScript
- Maven, Postman, Docker

## Project status
This is a starter scaffold. The backend and frontend folders contain organized placeholders; business logic, authentication, APIs, and UI still need to be implemented.

## Structure
- `frontend/` – browser interface
- `backend/` – Spring Boot application
- `database/` – SQL schema and sample data
- `docs/` – architecture and API notes
- `postman/` – API collection
- `docker/` – database container files

## Getting started
1. Generate a Spring Boot project at https://start.spring.io using Java 21 and Maven.
2. Select Spring Web, Spring Data JPA, MySQL Driver, Spring Security, Validation, and Spring Boot Starter Test.
3. Place the generated project files in `backend/` (replace the placeholder `pom.xml` if needed).
4. Create a MySQL database using `database/schema.sql`.
5. Configure local database credentials in `backend/src/main/resources/application.properties`.
6. Implement the modules following `docs/architecture.md`.

Never commit real passwords, JWT secrets, or API keys.
