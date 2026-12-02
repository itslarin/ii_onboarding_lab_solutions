# Spec Delta

## MODIFIED Requirements

### Requirement: Создание короткой ссылки

Система SHALL принимать `POST /links` c JSON-телом `{"longUrl": "..."}` и при
валидном `longUrl` возвращать `201 Created` с JSON-телом, содержащим
сгенерированный `shortCode` (ровно 6 символов из алфавита Base62
`[0-9a-zA-Z]`) и `shortUrl` вида `http://localhost:8080/{shortCode}`, а также
header `Location: /{shortCode}`. Если `longUrl` уже сокращался ранее, система
SHALL возвращать `200 OK` с тем же `shortCode` и `shortUrl`, что и при первом
создании (дедупликация). Сравнение `longUrl` SHALL быть точным (побайтовым),
без нормализации. Проверка валидности `longUrl` SHALL выполняться до поиска в
хранилище: невалидный URL никогда не участвует в дедупликации.

#### Scenario: Валидный longUrl создаёт ссылку (C1)
- **GIVEN** запрос с `Content-Type: application/json` и телом `{"longUrl": "https://example.com/some/path"}`
- **WHEN** выполняется `POST /links`
- **THEN** ответ `201 Created`, тело содержит `shortCode`, совпадающий с `[0-9a-zA-Z]{6}`, и `shortUrl`, совпадающий с `http://localhost:8080/[0-9a-zA-Z]{6}`, header `Location: /{shortCode}`

#### Scenario: Повторный POST с тем же longUrl (C13)
- **GIVEN** выполнен `POST /links` с телом `{"longUrl": "https://example.com/duplicate"}`, ответ — `201 Created` с кодом `X`
- **WHEN** выполняется повторный `POST /links` с тем же телом
- **THEN** ответ `200 OK`, тело содержит тот же `shortCode` `X` и тот же `shortUrl` (дедупликация; новое поведение вместо «два разных кода»)

#### Scenario: longUrl отсутствует, null, пустой или из пробелов (C2–C4)
- **GIVEN** запрос с телом `{}`, `{"longUrl": null}`, `{"longUrl": ""}` или `{"longUrl": "   "}`
- **WHEN** выполняется `POST /links`
- **THEN** ответ `400` с телом `{"error": "longUrl is required"}`

#### Scenario: longUrl с недопустимой схемой (C5)
- **GIVEN** запрос с телом `{"longUrl": "ftp://example.com"}`
- **WHEN** выполняется `POST /links`
- **THEN** ответ `400` с телом `{"error": "longUrl must start with http:// or https://"}`

#### Scenario: longUrl длиннее 2048 символов (C6)
- **GIVEN** запрос с `longUrl` длиной 2049 символов, начинающимся с `https://`
- **WHEN** выполняется `POST /links`
- **THEN** ответ `400` с телом `{"error": "longUrl must be at most 2048 characters"}`

#### Scenario: Разные longUrl дают разные коды (C3)
- **GIVEN** запросы с телами `{"longUrl": "https://example.com/a"}` и `{"longUrl": "https://example.com/b"}`
- **WHEN** выполняются оба `POST /links`
- **THEN** оба ответа `201 Created`, значения `shortCode` различаются

#### Scenario: Повторный POST с невалидным longUrl не дедуплицируется (C11)
- **GIVEN** запрос с телом `{"longUrl": "ftp://example.com"}`, для которого такой невалидный URL уже отправлялся
- **WHEN** запрос повторяется
- **THEN** оба ответа `400` с телом `{"error": "longUrl must start with http:// or https://"}` (валидация выполняется до поиска в хранилище; невалидный URL не сохраняется и не дедуплицируется)

#### Scenario: Дедупликация точного совпадения без нормализации
- **GIVEN** выполнен `POST /links` с `{"longUrl": "https://example.com/Path"}`
- **WHEN** выполняется `POST /links` с `{"longUrl": "https://example.com/path"}` (другой регистр) и с `{"longUrl": "https://example.com/Path/"}` (завершающий слеш)
- **THEN** оба запроса возвращают `201 Created` с новыми кодами (сравнение побайтовое, нормализации нет)
