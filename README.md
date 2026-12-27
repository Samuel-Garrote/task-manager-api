# Task Manager API

![CI/CD](https://github.com/Samuel-Garrote/task-manager-api/actions/workflows/ci.yml/badge.svg)

REST API to manage projects and tasks, built with Spring Boot. Users register, log in with JWT and work only with their own projects and tasks.

**Live demo (first version of the project, same features):** https://task-management-service-frontend.vercel.app

## Tech stack

Java 21 · Spring Boot 4 · Spring Data JPA · PostgreSQL · Spring Security + JWT · Apache Kafka · JUnit 5 / Mockito · Docker

## Architecture

Layered architecture: controller → service → repository.

```
config        security and Kafka error handling
controller    REST endpoints
dto           requests and responses (records)
exception     custom exceptions and global handler
mapper        entity to response
messaging     Kafka event, producer and consumer
model         JPA entities
repository    Spring Data JPA repositories
security      JWT service and filter
service       business logic
```

It's a CRUD with simple rules, so layers keep it clear without extra files.

## Endpoints

| Method | Route | Description |
|---|---|---|
| POST | `/auth/register` | Create an account |
| POST | `/auth/login` | Log in, returns a JWT |
| POST | `/projects` | Create a project |
| GET | `/projects` | List my projects |
| POST | `/tasks` | Create a task |
| GET | `/tasks/{id}` | Get a task |
| PUT | `/tasks/{id}` | Update a task |
| DELETE | `/tasks/{id}` | Delete a task |
| GET | `/tasks/project/{projectId}` | List the tasks of a project |

Everything except `/auth` needs the header `Authorization: Bearer <token>`.

Errors: 400 (validation), 401 (no valid token or wrong credentials), 404 (it doesn't exist or belongs to another user) and 409 (username already taken).

## Kafka

When a task is created, a `TaskCreatedEvent` is sent to the `task-created` topic. If Kafka is down, the task is still saved and the error is logged. The consumer retries 3 times and then sends the message to a dead-letter topic.

## Running it

```bash
docker compose up -d
./mvnw spring-boot:run
```

The API runs on `http://localhost:8085`. Set `JWT_SECRET` (at least 32 characters) outside your local machine.

## Tests

```bash
./mvnw test
```

They use an in-memory H2 database, so Docker isn't needed.

## CI/CD

On every push to `main`, GitHub Actions runs the tests. If they pass, it builds the Docker image and publishes it to GitHub Container Registry.
