# AlgoLearn: Progress server (backend)

The student's progress (finished lessons, quiz attempts, best scores) is kept by a small **Spring Boot** server with an **H2** database. The desktop app talks to it through a REST API.

```
JavaFX app  ──HTTP + JSON──▶  Spring Boot server  ──SQL──▶  H2 database
(ProgressManager,             (ProgressController,          (~/.algolearn/db)
 ApiProgressStore)             ProgressRepository)
```

## Run it

1. Start the server first: `mvn spring-boot:run`, or in IntelliJ open `src/main/java/com/algolearn/server/ProgressServer.java` and press the green ▶ next to `main`.
2. Then start the app as usual.

The app prints `Progress: connected to the progress server at http://localhost:8080`. If the server isn't running, the app still works: it prints a message and saves progress in `~/.algolearn/progress.properties` instead.

## REST API

| Method | Path | Body | Answer |
|---|---|---|---|
| GET | `/api/progress` | | Finished lessons, best scores and passes |
| POST | `/api/progress/lessons` | `{"level":"EASY","index":0}` | 204 |
| POST | `/api/progress/quiz-attempts` | `{"level":"EASY","percent":80,"passed":true}` | 201 |
| GET | `/api/progress/quiz-attempts` | | Every quiz attempt, oldest first |
| DELETE | `/api/progress` | | Resets everything, 204 |

Bad input (an unknown level, a score below 0 or above 100) is refused with `400 Bad Request`.

## Database

Two tables, created by `src/main/resources/schema.sql`:

- `lesson_progress (level, lesson_index)`: one row per finished lesson. The primary key stops a lesson being saved twice.
- `quiz_attempt (id, level, percent, passed, taken_at)`: one row per quiz attempt.

The best score and "passed" are calculated with SQL (`MAX(percent) ... GROUP BY level`), so a worse attempt can never lower the best score or take a pass away.

To look inside the database, open http://localhost:8080/h2-console while the server runs, set the JDBC URL to `jdbc:h2:file:~/.algolearn/db/algolearn`, user `sa`, empty password.

## Tests

`ProgressServerTest` starts the real server on a free port with an in-memory database and checks the API over HTTP.
