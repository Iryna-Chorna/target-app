# target-app

A small task manager used as the test target for the automation framework.

## Features
- Create a task with a title (blank titles are rejected)
- Mark a task done or not done
- Delete a task
- Health check endpoint

## Run

    ./mvnw spring-boot:run      # or: mvn spring-boot:run
    open http://localhost:8080

## Test

    mvn test

## REST API

| Method | Path               | Body                 | Success | Errors            |
|--------|--------------------|----------------------|---------|-------------------|
| GET    | /api/health        | –                    | 200     | –                 |
| GET    | /api/tasks         | –                    | 200     | –                 |
| POST   | /api/tasks         | {"title": "..."}     | 201     | 400 blank title   |
| PATCH  | /api/tasks/{id}    | {"done": true/false} | 200     | 404 unknown id    |
| DELETE | /api/tasks/{id}    | –                    | 204     | 404 unknown id    |

Data is kept in an in-memory H2 database and is reset on restart.
H2 console: http://localhost:8080/h2-console (JDBC URL: jdbc:h2:mem:tasks)
