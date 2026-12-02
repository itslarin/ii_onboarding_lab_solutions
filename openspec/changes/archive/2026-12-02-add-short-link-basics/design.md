# Design

## Context

See `proposal.md` — Why. The project is a greenfield Kotlin/Spring Boot Maven module: `pom.xml` is configured but `src/main` and `src/test` are empty. `openspec/config.yaml` fixes the hexagonal layering (adapter → application → domain, pure Kotlin domain). The two capability specs (`link-creation`, `link-redirect`) define the observable contract; this document decides the internal structure.

## Goals / Non-Goals

**Goals:**
- Hexagonal skeleton with a pure `domain/`, use cases and ports in `application/`, and Spring/JPA-free adapters.
- Input validation and code generation modeled as domain behavior (per product decision: the service *is* the shortener).
- A single error contract (`{"error": "..."}`) covering validation, malformed JSON, and media-type errors.
- Automated enforcement of architecture rules in the test suite.
- A structure that survives lab 02's MODIFIED deduplication requirement without moving classes between layers.

**Non-Goals:**
- Persistence beyond `ConcurrentHashMap`, deduplication, custom codes, statistics, configuration of the base URL, auth/rate limiting (see proposal Out of Scope).
- Testing the collision-exhaustion 500 path.

## Decisions

### D1. Layer responsibilities

```
domain/            Link, ShortCode (value), UrlValidation, ShortCodeGenerator (pure algorithm)
application/       CreateShortLink, ResolveShortLink use cases + ports:
  port/in/           CreateShortLinkUseCase, ResolveShortLinkUseCase
  port/out/          LinkRepository
adapter/in/web/    LinkController, request/response DTOs, RestExceptionHandler
adapter/out/persistence/ InMemoryLinkRepository
```

Dependencies point inward only. The use cases own the orchestration (validate → generate (retry ≤3) → store), the domain owns rules and the code alphabet.

*Alternative considered:* URL validation via bean validation (`@Valid` + constraints on the DTO). Rejected — it would split the rules between annotation and code, embed framework behavior into the contract, and make lab 02's change (which can affect the same input rules) harder to locate. Validation stays in domain as returned `ValidationError`s; the controller only maps them to 400.

### D2. Code generation is domain logic, not a port

`ShortCodeGenerator` is a pure object/class in `domain/` (Base62 alphabet `[0-9a-zA-Z]`, length 6). It exposes `generate(): String` and a `Base62` validity check reused by resolve. Collision handling (≤3 retries, then `500`) lives in the `CreateShortLink` use case, because it needs the repository (`exists`). No `ShortCode` generator port is introduced.

*Alternative considered:* a `RandomProvider` port to inject `Random` for deterministic tests. Rejected for this lab: tests only need to assert the format `^[0-9a-zA-Z]{6}$`, so a real random generator is sufficient. If a later lab needs deterministic codes, a seeded constructor-injected `Random` inside the domain class is enough — no port required.

### D3. Ports and contracts

- `application/port/out/LinkRepository`
  - `save(link: Link)`
  - `findByShortCode(shortCode: String): Link?`
  - `existsByShortCode(shortCode: String): Boolean`
  Implemented by `adapter/out/persistence/InMemoryLinkRepository` over `ConcurrentHashMap<String, Link>`.
- `application/port/in/CreateShortLinkUseCase` — `create(longUrl: String): Link` (may throw domain validation errors)
- `application/port/in/ResolveShortLinkUseCase` — `resolve(shortCode: String): String?` (returns the long URL, null when not found)

No new ports besides `LinkRepository`; HTTP and JSON are the framework's job and stay in the web adapter.

### D4. Error model

Domain throws typed failures (e.g. `InvalidLongUrl(code)` set), never Spring exceptions. `RestExceptionHandler` (`@RestControllerAdvice`) maps:
- `InvalidLongUrl` → 400 with the message matching its validation code
- `HttpMessageNotReadableException` → 400 `{"error": "malformed request body"}`
- `HttpMediaTypeNotSupportedException` → 415 `{"error": "unsupported media type"}`
- `MissingServletRequestParameterException` / missing field (Jackson `null` for absent `longUrl`) → 400 `{"error": "longUrl is required"}`
- Not-found resolve → 404 `{"error": "short code not found"}`

DTOs (`CreateLinkRequest`, `CreateLinkResponse`, `ErrorResponse`) are Kotlin `data class`es, separate from domain `Link`. The controller builds `shortUrl` with a `BASE_URL = "http://localhost:8080"` constant (lab 02 moves it to config).

### D5. Architecture-rule tests (ArchUnit)

Test-scope dependency `com.tngtech.archunit:archunit-junit5` (fixed version, added to `pom.xml` — no floating versions). Rules encoded as tests under `src/test/kotlin/.../architecture/`:
- `domain` classes must not depend on `application`, `adapter`, or any Spring/Jackson/JPA type.
- `application` must not depend on `adapter`.
- `adapter` may depend on `application` and `domain`, not the reverse.
- No field injection (`@Autowired` on fields) across `com.example.shortlink`.

*Alternative considered:* Konsist — rejected by the product owner. ArchUnit is retained as the single architecture-enforcement tool.

### D6. Test strategy

- Integration tests (`@SpringBootTest` + MockMvc), `@Tag("lab01")`, named `should_<expected>_when_<condition>` and annotated `@DisplayName` with the lab case ids C1–C13, from the capability specs' scenarios.
- A small domain-level unit test for `ShortCodeGenerator` (format and Base62 alphabet) keeps the rules anchored without framework boot.
- C13 uses a fresh state; a `@DirtiesContext` or per-test unique URL avoids cross-test coupling with the shared in-memory store.

### D7. Package layout

```
com.example.shortlink
├── shortlink.Application (main)
├── domain/            Link, ShortCode, UrlValidator, ShortCodeGenerator
├── application/
│   ├── usecase/       CreateShortLink, ResolveShortLink
│   └── port/          in/*, out/*
└── adapter/
    ├── in/web/        LinkController, dto/*, RestExceptionHandler
    └── out/persistence/ InMemoryLinkRepository
```

## Risks / Trade-offs

- **Shared in-memory store across tests** → Mitigation: unique URLs per test; C13 explicitly verifies distinct codes.
- **Case-sensitive lookups** rely on a String-keyed `ConcurrentHashMap`; Base62-only check prevents weird route collisions → Mitigation: validate code charset before lookup; both mismatch paths return the same 404.
- **Base URL hardcoded** → Deliberate for lab 01; lab 02 introduces configuration. A single constant localizes the change.
- **Spring Boot 4 / Kotlin 2.0 combination** → Mitigation: build after the first story to catch plugin/compat issues early; the pom is preconfigured with the Kotlin Spring plugin already.

## Migration Plan

Greenfield: no live data, no external consumers. Deploy = build and run. Rollback = revert commits; no persisted state to migrate.

## Open Questions

None blocking. The 500-on-collision-exhaustion path is specified as behavior but intentionally untested (assignment).
