# link-redirect Specification

## Purpose

Lets clients follow a short link: the service resolves a short code to the long URL stored for it and issues an HTTP redirect, matching codes strictly (case-sensitive, Base62-only).

## Requirements

### Requirement: Redirect for an existing short code

The system SHALL respond to `GET /{code}` for a stored short code with `302 Found`, a `Location` header equal to the stored long URL, and an empty body.

#### Scenario: Existing code redirects to the original URL (C9)

- **GIVEN** a short link was created for `https://example.com/target`
- **WHEN** the client sends `GET /{shortCode}` with the exact stored short code
- **THEN** the response status is `302 Found`
- **AND** the `Location` header is `https://example.com/target`
- **AND** the response body is empty

### Requirement: Not-found semantics for unknown or invalid codes

The system SHALL respond to `GET /{code}` with `404 Not Found` and body `{"error": "short code not found"}` when the code is not stored under its exact case, contains characters outside `[0-9a-zA-Z]`, or is otherwise not resolvable. Lookup MUST be case-sensitive: codes differing only in case are distinct.

#### Scenario: Unknown code (C10)

- **GIVEN** no link is stored under the code `zzZZzz`
- **WHEN** the client sends `GET /zzZZzz`
- **THEN** the response status is `404 Not Found` with body `{"error": "short code not found"}`

#### Scenario: Code in a different case than stored (C11)

- **GIVEN** a short link was created and stored under the code `aB3xY9`
- **WHEN** the client sends `GET /ab3xy9` (same characters, different case)
- **THEN** the response status is `404 Not Found` with body `{"error": "short code not found"}`

#### Scenario: Code with characters outside Base62 (C12)

- **GIVEN** a request for a code that contains a character outside `[0-9a-zA-Z]`
- **WHEN** the client sends `GET /aB3xY-`
- **THEN** the response status is `404 Not Found` with body `{"error": "short code not found"}`
