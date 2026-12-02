# link-creation Specification

## Purpose

Lets clients turn a long URL into a short link: the service validates the input, generates a random 6-character Base62 short code, and returns the coordinates (short code and absolute short URL) needed to use the link afterwards.

## Requirements

### Requirement: Create a short link from a valid long URL

The system SHALL accept `POST /links` with a JSON body `{"longUrl": "..."}` and respond `201 Created` with a `Location: /{shortCode}` header and a JSON body containing `shortCode` and `shortUrl`, where `shortUrl` is `http://localhost:8080/{shortCode}`.

#### Scenario: Valid long URL is shortened (C1)

- **GIVEN** the service is running
- **WHEN** the client sends `POST /links` with `{"longUrl": "https://example.com/some/path"}`
- **THEN** the response status is `201 Created`
- **AND** the `Location` header is `/{shortCode}`
- **AND** the body contains `shortCode` (6 characters from `[0-9a-zA-Z]`) and `shortUrl` equal to `http://localhost:8080/{shortCode}`

### Requirement: longUrl is mandatory

The system SHALL reject a create request whose `longUrl` is missing from the JSON, `null`, an empty string, or whitespace-only with `400 Bad Request` and body `{"error": "longUrl is required"}`.

#### Scenario: longUrl field absent (C2)

- **GIVEN** the request body is `{}`
- **WHEN** the client sends `POST /links` with that body and `Content-Type: application/json`
- **THEN** the response status is `400 Bad Request` with body `{"error": "longUrl is required"}`

#### Scenario: longUrl is empty (C3)

- **GIVEN** the request body is `{"longUrl": ""}`
- **WHEN** the client sends `POST /links` with that body and `Content-Type: application/json`
- **THEN** the response status is `400 Bad Request` with body `{"error": "longUrl is required"}`

#### Scenario: longUrl is whitespace only (C4)

- **GIVEN** the request body is `{"longUrl": "   "}`
- **WHEN** the client sends `POST /links` with that body and `Content-Type: application/json`
- **THEN** the response status is `400 Bad Request` with body `{"error": "longUrl is required"}`

### Requirement: longUrl scheme must be http or https

The system SHALL reject a create request whose `longUrl` does not start with `http://` or `https://` with `400 Bad Request` and body `{"error": "longUrl must start with http:// or https://"}`.

#### Scenario: Unsupported scheme (C5)

- **GIVEN** the request body is `{"longUrl": "ftp://example.com"}`
- **WHEN** the client sends `POST /links` with that body and `Content-Type: application/json`
- **THEN** the response status is `400 Bad Request` with body `{"error": "longUrl must start with http:// or https://"}`

### Requirement: longUrl length limit

The system SHALL reject a create request whose `longUrl` is longer than 2048 characters with `400 Bad Request` and body `{"error": "longUrl must be at most 2048 characters"}`.

#### Scenario: longUrl exceeds 2048 characters (C6)

- **GIVEN** a URL whose scheme is `https://` and whose total length is 2049 characters
- **WHEN** the client sends `POST /links` with that URL and `Content-Type: application/json`
- **THEN** the response status is `400 Bad Request` with body `{"error": "longUrl must be at most 2048 characters"}`

### Requirement: Malformed JSON body

The system SHALL reject a create request whose body is not valid JSON with `400 Bad Request` and body `{"error": "malformed request body"}`.

#### Scenario: Body is not parseable JSON (C7)

- **GIVEN** the request body is `{`
- **WHEN** the client sends `POST /links` with that body and `Content-Type: application/json`
- **THEN** the response status is `400 Bad Request` with body `{"error": "malformed request body"}`

### Requirement: JSON content type required

The system SHALL reject a create request whose `Content-Type` is not `application/json` with `415 Unsupported Media Type` and body `{"error": "unsupported media type"}`.

#### Scenario: Text/plain body (C8)

- **GIVEN** the request body is a plain string
- **WHEN** the client sends `POST /links` with `Content-Type: text/plain`
- **THEN** the response status is `415 Unsupported Media Type` with body `{"error": "unsupported media type"}`

### Requirement: No deduplication of long URLs

The system SHALL generate a fresh short code for every successful create request, even when the same `longUrl` is submitted repeatedly; the system MUST NOT return an existing short code for a repeated `longUrl`.

#### Scenario: Same longUrl creates distinct short codes (C13)

- **GIVEN** a short link was already created for `https://example.com/dup`
- **WHEN** the client sends `POST /links` again with the same `longUrl`
- **THEN** the response status is `201 Created`
- **AND** the returned `shortCode` differs from the previously issued one
