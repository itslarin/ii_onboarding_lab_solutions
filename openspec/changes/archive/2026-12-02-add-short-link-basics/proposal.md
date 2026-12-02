# Proposal: add-short-link-basics

## Why

Lab 01 of the onboarding course requires the minimal working short link service: create a short link and redirect by it, with in-memory storage. This change also establishes the hexagonal skeleton and the OpenSpec workflow that later labs build on — lab 02 intentionally modifies the no-deduplication contract to exercise OpenSpec MODIFIED requirements, so lab 01 must express "no deduplication" as an explicit spec requirement.

## What Changes

- New REST API:
  - `POST /links` — create a short link from a validated long URL (201, `Location`, `shortUrl`)
  - `GET /{code}` — resolve a short code to the stored long URL (302 redirect)
- New domain model `Link` (`shortCode`, `longUrl`) in pure Kotlin, with 6-char Base62 random code generation (collision → up to 3 retries → 500)
- In-memory storage (`ConcurrentHashMap<String, Link>`) behind a repository port; adapter implementation
- Unified error format `{"error": "..."}` via `@RestControllerAdvice`, covering validation errors, malformed JSON (400), and unsupported media type (415)
- Hexagonal layering: `domain/` (no framework imports), `application/` (use cases + ports), `adapter/in/web`, `adapter/out/persistence` (in-memory)
- Test suite covering lab scenarios C1–C13 (`@Tag("lab01")`, MockMvc) plus automated architecture-rule tests (domain purity, dependency direction)

## Capabilities

### New Capabilities

- `link-creation`: creating a short link from a long URL — input validation rules, Base62 code generation, absence of deduplication, and the 201 response contract
- `link-redirect`: resolving a short code to the stored long URL — 302 redirect, case-sensitive lookup, and 404 semantics for unknown, wrong-case, and non-Base62 codes

### Modified Capabilities

None — the project has no existing specs.

## Impact

- **New code** under `src/main/kotlin/com/example/shortlink/`: `domain/`, `application/`, `adapter/in/web/`, `adapter/out/persistence/`; tests under `src/test/kotlin/`
- **API surface**: two endpoints with a JSON contract and a unified error body; no existing consumers, so no compatibility concerns
- **Dependencies**: only starters already in `pom.xml` (spring-web, validation, jackson-kotlin); an architecture-test library (ArchUnit or Konsist — decided in design.md) is added as test scope
- **Affected layers**: all four are created by this change — domain, application, adapter/in/web, adapter/out/persistence
- **OpenSpec**: two new capability specs (`link-creation`, `link-redirect`)

## Rollback Plan

Revert the change's commits. The service holds no persistent data, has no external integrations, and no consumers depend on the API yet — removal is zero-impact. The `openspec/` change artifacts are removed by the normal archive flow rather than rollback.

## Out of Scope

Per the lab assignment (deliberate simplifications — several become lab 02 work):

- Deduplication (one longUrl → one shortCode): explicitly absent, stated as a spec requirement so lab 02 can mark it MODIFIED
- Custom (user-chosen) short codes
- Persistent storage (H2/PostgreSQL) — in-memory only, data lost on restart
- Redirect statistics
- Base URL moved to configuration — hardcoded `http://localhost:8080` in this lab
- Authentication, rate limiting
- Collision-500 path is not covered by tests (per assignment)
