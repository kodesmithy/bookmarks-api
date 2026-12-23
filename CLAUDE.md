# bookmarks-api

## Overview

A small REST API for saving bookmarks. The endpoints, validation rules and error format are described in `README.md`; keep it up to date when they change.

## Stack

Java 21, Spring Boot 4.2 (Spring MVC, Spring Data JPA, Bean Validation), Flyway, H2 in memory, Lombok, Gradle Kotlin DSL. Spring Boot manages dependency versions, so don't add versions for libraries it already covers.

## Layout

Under `src/main/java/io/github/kodesmithy/bookmarks`, organized by layer:

- `controller`: HTTP only
- `dto`: request and response records
- `service`: logic and transactions
- `repository`: Spring Data interfaces
- `model`: JPA entities
- `validation`: custom constraints
- `exception`: exceptions and the problem details handler

Dependencies point one way: `controller`, `service`, `repository`, `model`. Tests mirror these packages. The database schema is in `src/main/resources/db/migration`.

## Commands

- Full check, the same one CI runs: `./gradlew build`
- One test class: `./gradlew test --tests '*BookmarkControllerTest'`
- Fix formatting (google-java-format): `./gradlew spotlessApply`
- Run on port 8080: `./gradlew bootRun`

## Conventions

- The API takes and returns records from `dto`, never entities.
- Lombok: `@Getter`, `@RequiredArgsConstructor`, `@NoArgsConstructor`, `@Slf4j`. No `@Data` or `@EqualsAndHashCode` on entities.
- Errors are problem details. Throw an exception that extends `ErrorResponseException`; don't build error bodies in controllers.
- Configuration goes in `application.yml`.
- Every change has tests: `@WebMvcTest` for HTTP behavior, `@DataJpaTest` for queries, and `BookmarkApiEndToEndTest` for the whole flow.

## Gotchas

- Never edit an existing Flyway migration. Add the next `V<n>__description.sql`. Hibernate only validates, so an entity change without a migration fails at startup.
- The column lengths in the migration, the entity and the request's `@Size` limits must agree.
- The repository uses SHA-256 git objects: commit ids have 64 characters.
- Don't change `.github/workflows/`.

## Verification

`./gradlew build` passes. Run `./gradlew spotlessApply` first if only formatting fails.
