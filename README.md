# Portfolio backend

A Java backend for managing portfolio personal information, skills, education, and work experience. It exposes REST endpoints and a server-rendered personal-information form.

## Stack

- Java 17, Spring Boot 3.5.16, Maven Wrapper
- Spring Web, JDBC, Bean Validation, and Thymeleaf
- PostgreSQL and Lombok

## Setup and configuration

Install JDK 17 and make a PostgreSQL database available. The Maven Wrapper downloads Maven if needed. Configure the datasource using environment variables rather than committing credentials:

```bash
export SPRING_DATASOURCE_URL='jdbc:postgresql://localhost:5432/<database>'
export SPRING_DATASOURCE_USERNAME='<username>'
export SPRING_DATASOURCE_PASSWORD='<password>'
```

**Database warning:** `spring.sql.init.mode=always` is configured in `src/main/resources/application.properties`. On application startup, `schema.sql` drops and recreates the `experiences`, `educations`, `skills`, and `personal_info` tables, and `data.sql` inserts sample records. Use a disposable database. To prevent this initialization, set `SPRING_SQL_INIT_MODE=never` and provision a compatible schema separately.

The checked-in configuration contains database credentials. Do not reuse them; rotate them and supply your own securely.

## Run

From the project root, after configuring the datasource:

```bash
./mvnw spring-boot:run
```

The personal-information form is available at `/form`. Its submission posts to `/personal-info-save` and redirects to `/`.

## Tests

```bash
./mvnw test
```

The existing test loads the Spring application context. It uses the application datasource configuration, so configure an isolated database and account for the startup SQL warning above before running it.

## HTTP endpoints

The REST controllers accept JSON request bodies for POST and PUT operations.

| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/api/test-personal-info/all` | List personal information |
| GET, PUT, DELETE | `/api/test-personal-info/{id}` | Retrieve, update, or delete personal information |
| POST | `/api/test-personal-info` | Create personal information |
| GET, POST | `/api/skill`, `/api/education`, `/api/experience` | List or create records |
| GET, PUT, DELETE | `/api/skill/{id}`, `/api/education/{id}`, `/api/experience/{id}` | Retrieve, update, or delete a record |
| GET | `/api/skill/personal-info/{id}` | List skills for a personal-information record |
| GET | `/form` | Display the personal-information form |
| POST | `/personal-info-save` | Save the form and redirect to `/` |

The repository does not define a controller mapping for the redirect target `/`.
