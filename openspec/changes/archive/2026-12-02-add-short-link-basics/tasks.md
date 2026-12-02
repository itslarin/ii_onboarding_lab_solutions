# Tasks

## 1. Project bootstrap

- [x] 1.1 Add ArchUnit (`com.tngtech.archunit:archunit-junit5`, fixed version) to `pom.xml` test scope; verify `mvn -q dependency:resolve` succeeds
- [x] 1.2 Create `com.example.shortlink` package skeleton (`domain/`, `application/port/{in,out}/`, `application/usecase/`, `adapter/in/web/`, `adapter/out/persistence/`) with a `ShortLinkApplication` main class; verify `mvn -q compile` succeeds

## 2. Domain

- [x] 2.1 Implement `domain/Link` (`shortCode`, `longUrl`) and `domain/UrlValidator` covering required / blank / scheme / 2048-length rules with typed validation errors; verify unit tests for each rule pass
- [x] 2.2 Implement `domain/ShortCodeGenerator` (length 6, alphabet `[0-9a-zA-Z]`) and Base62 code validator; verify a unit test asserts a large sample matches `^[0-9a-zA-Z]{6}$` and rejects non-Base62 input

## 3. Application

- [x] 3.1 Define `port/out/LinkRepository` and `port/in/CreateShortLinkUseCase`, `ResolveShortLinkUseCase`; verify the module compiles with no adapter imports
- [x] 3.2 Implement `CreateShortLink` use case (validate → generate with ≤3 collision retries → save); verify via unit test with a stub repository that a collision triggers regeneration and exhaustion maps to a 500-level failure
- [x] 3.3 Implement `ResolveShortLink` use case (case-sensitive lookup, null on miss); verify unit tests for hit, wrong case, and non-Base62 codes pass

## 4. Persistence adapter

- [x] 4.1 Implement `InMemoryLinkRepository` over `ConcurrentHashMap<String, Link>`; verify unit tests for save / find-by-code / exists, including case sensitivity, pass

## 5. Web adapter — create link

- [x] 5.1 Implement `LinkController.create` + `CreateLinkRequest` / `CreateLinkResponse` DTOs returning 201, `Location: /{shortCode}`, and `http://localhost:8080/{shortCode}`; verify C1 integration test passes
- [x] 5.2 Implement `RestExceptionHandler` mapping domain validation errors, missing/blank `longUrl`, `HttpMessageNotReadableException`, and `HttpMediaTypeNotSupportedException` to `{"error": "..."}`; verify C2–C8 integration tests pass
- [x] 5.3 Verify C13 (no deduplication: repeated `longUrl` yields a different `shortCode`) integration test passes

## 6. Web adapter — redirect

- [x] 6.1 Implement `LinkController.resolve` returning 302 with `Location` and empty body, and 404 `{"error": "short code not found"}` otherwise; verify C9–C12 integration tests pass

## 7. Architecture guardrails

- [x] 7.1 Write ArchUnit tests: `domain` has no dependency on `application`/`adapter`/Spring/Jackson; `application` has no dependency on `adapter`; no field injection; verify `mvn test` fails if any rule is intentionally broken (temporarily) and passes when reverted

## 8. Integration verification

- [x] 8.1 Run `mvn clean package`; verify the build is green, all C1–C13 `lab01`-tagged tests execute, and the app started with the test profile serves both endpoints
- [x] 8.2 Update `README.md` with the two endpoints and the `mvn spring-boot:run` / `mvn test` commands; verify the documented commands run as written

## Workflow follow-up

- Commit after each task above (project rule).
- Do not modify `openspec/specs/` or `openspec/archive/` directly; sync through `propose → apply → archive`.
- Archive with `/opsx-archive` after review.
