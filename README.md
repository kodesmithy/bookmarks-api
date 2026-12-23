# bookmarks-api

A small REST API for saving bookmarks, built with Java 21, Spring Boot, Spring Data JPA, Flyway and an in-memory H2 database. Data is lost when the app stops.

## Build and run

You need JDK 21. Gradle comes with the wrapper.

```sh
./gradlew build          # compile, test and check formatting
./gradlew bootRun        # start on http://localhost:8080
./gradlew spotlessApply  # fix formatting
```

## API

| Request | Success | Errors |
|---|---|---|
| `POST /bookmarks` | 201 with a `Location` header | 400 |
| `GET /bookmarks` | 200, newest first | |
| `GET /bookmarks/{id}` | 200 | 404 |
| `DELETE /bookmarks/{id}` | 204 | 404 |

`url` must be an `http` or `https` address of at most 2048 characters. `title` is required, at most 255 characters.

```sh
curl -i -H 'Content-Type: application/json' \
  -d '{"url": "https://example.com", "title": "Example"}' \
  http://localhost:8080/bookmarks

curl http://localhost:8080/bookmarks
curl http://localhost:8080/bookmarks/1
curl -i -X DELETE http://localhost:8080/bookmarks/1
```

Errors use the [problem details](https://www.rfc-editor.org/rfc/rfc9457) format:

```json
{"status": 400, "title": "Bad Request", "detail": "Invalid request content.",
 "errors": {"title": "must not be blank"}}
```

## Database changes

Flyway owns the schema. Add a new file in `src/main/resources/db/migration` (`V2__description.sql`) instead of editing an existing one.
