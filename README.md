# University Model - REST

My solution for the Spring REST task. It is a small Spring Boot app with REST endpoints for students and courses.

## What I used

- Java 21
- Spring Boot 3.4.2 (Web, Data JPA, Validation)
- H2 database (in memory), PostgreSQL driver is also in the pom
- Lombok
- JUnit + MockMvc for tests

## How to run

```
mvn spring-boot:run
```

The app starts on http://localhost:8080 and uses an in-memory H2 database, so no setup is needed.

To use PostgreSQL set these environment variables: `DB_URL`, `DB_USER`, `DB_PASSWORD`, `DB_DRIVER=org.postgresql.Driver`.

To run the tests:

```
mvn test
```

## Endpoints

Students (`/student`) and courses (`/course`) work the same way.

| Method | URL | What it does |
|--------|-----|--------------|
| GET | `/student?page=0&size=10` | page of students (defaults: page = 0, size = 10) |
| GET | `/student/{id}` | one student |
| POST | `/student` | create a student |
| PUT | `/student/{id}` | update a student |
| DELETE | `/student/{id}` | delete a student |

The list response looks like this:

```json
{
  "content": [ { "id": 1, "firstName": "Ann", "lastName": "Lee", "email": "ann@mail.com", "birthDate": "2000-01-01" } ],
  "size": 10,
  "page": 0
}
```

Student body (create and update):

```json
{ "firstName": "Ann", "lastName": "Lee", "email": "ann@mail.com", "birthDate": "2000-01-01" }
```

Course body (create and update):

```json
{ "title": "Java", "description": "Intro course", "credits": 5 }
```

## Status codes

- 200 - ok, 201 - created, 204 - deleted
- 400 - bad request (validation failed, broken JSON, wrong page or size)
- 404 - student or course not found
- 422 - can't create or update (for example the email or the course title already exists)

Errors are handled in one place, `GlobalExceptionHandler` (`@RestControllerAdvice`), and look like this:

```json
{ "status": 404, "error": "Not Found", "message": "Student with id 5 not found", "details": [] }
```

## Project structure

```
src/main/java/edu/epam/fop/web
  Main.java
  common/    exceptions, error and page DTOs, GlobalExceptionHandler
  student/   entity, repository, service, controller, DTOs
  course/    entity, repository, service, controller, DTOs
```

All input DTOs (`*CreateRequest`, `*UpdateRequest`) are validated with Jakarta annotations like `@NotBlank`, `@Email`, `@Min`.
