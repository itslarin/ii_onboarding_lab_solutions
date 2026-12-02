# Short Link Service — учебный проект онбординга

Демо-проект для онбординга по OpenCode + OpenSpec. Здесь вы проходите
полный цикл Spec-Driven Development: формулируете изменение, реализуете
его, архивируете спеку. Каждая лаба — отдельная задача, которая
добавляется в `main` администратором.

## Что уже есть в `main`

- Каркас Spring Boot приложения: `Application.kt`.
- Настройки OpenCode (`opencode.json`) и правила для AI (`AGENTS.md`).
- Инициализированный OpenSpec (`openspec/config.yaml`).
- Постановки лаб в `docs/labs/`.

Чего **нет** в `main`: реализации лаб и спек. Всё это вы создаёте сами,
в своей ветке.

## Как проходить лабы

### 1. Создайте свою ветку

```bash
git checkout -b onboarding/<ваше-имя>
```

Ветка создаётся от main. Не мержьте в main — это учебный
репозиторий, main обновляет только администратор.

### 2. Прочитайте постановку лабы
Постановки лежат в docs/labs/. Например, для первой лабы:
docs/labs/lab01.md.

Там — контракты API, ограничения и корнер-кейсы. Это ваш вход в OpenSpec:
на основе постановки вы сформулируете proposal.

### 3. Запустите тесты лабы
Тесты вашей лабы лежат в `src/test/kotlin/lab01/` и отмечены `@Tag("lab01")`.
Их «позеленение» и есть критерий приёмки лабы.

```bash
# Только тесты текущей лабы
mvn test -Dtest.tags=lab01
```
** ИЛИ **
В pom.xml установите значение тэга <test.tags> соответствующей лабы, после чего запустите сборку и тесты

### 4. Пройдите цикл OpenSpec
propose — сформулируйте изменение: /opsx:propose (или
соответствующая команда OpenSpec). Результат — папка
openspec/changes/<change-name>/ с proposal.md, specs/, tasks.md.

apply — реализуйте код по задачам из tasks.md. Ориентир —
зелёные тесты вашей лабы.

archive — завершите изменение: /opsx:archive. Спека переезжает
в openspec/specs/, изменение — в openspec/archive/.

### 5. Заполните NOTES.md
В корне ветки создайте NOTES.md (5–10 строк):

что сделали;

где застряли;

что показалось неочевидным в OpenCode/OpenSpec;

что улучшили бы в постановке лабы.

Это не «сдача», а обратная связь для улучшения онбординга.

### 6. Переход к следующей лабе
Когда администратор добавит лабу 2 в main:

bash
git checkout main
git pull
git checkout onboarding/<ваше-имя>
git merge main
После этого в вашей ветке появятся docs/labs/lab02-*.md и тесты с
тегом lab02. Приступайте к следующей лабе тем же циклом.

# Правила
Не мержьте в main. Только pull из main.

Не коммитьте .env. Ключи храните в переменных окружения
(см. onboarding-hub/03-opencode-config-examples/secrets.md).

Спеки — в вашей ветке. openspec/changes/, openspec/specs/,
openspec/archive/ администратор не трогает.

# Сборка и запуск
```bash
# Сборка
mvn clean package

# Запуск локально
mvn spring-boot:run
```

# API (лаба 01)

## POST /links — создать короткую ссылку

```bash
curl -i -X POST http://localhost:8080/links \
  -H "Content-Type: application/json" \
  -d '{"longUrl": "https://example.com/some/path"}'
```

`201 Created`, заголовок `Location: /{shortCode}`, тело:

```json
{ "shortCode": "aB3xY9", "shortUrl": "http://localhost:8080/aB3xY9" }
```

## GET /{code} — перейти по короткой ссылке

```bash
curl -i http://localhost:8080/aB3xY9
```

`302 Found` с `Location: <исходный longUrl>` и пустым телом.

## Ошибки

Все ошибки в едином формате `{"error": "..."}`:

| Условие | Статус | `error` |
|---|---|---|
| `longUrl` отсутствует / null / пустой / пробелы | 400 | `longUrl is required` |
| `longUrl` не `http://` или `https://` | 400 | `longUrl must start with http:// or https://` |
| `longUrl` длиннее 2048 символов | 400 | `longUrl must be at most 2048 characters` |
| Тело не валидный JSON | 400 | `malformed request body` |
| `Content-Type` не `application/json` | 415 | `unsupported media type` |
| Короткий код не найден (включая другой регистр и не-Base62) | 404 | `short code not found` |

## Тесты

```bash
# Все тесты (включая тесты архитектурных правил)
mvn test

# Только тесты лабы 01
mvn test -Dtest.tags=lab01
```

Тесты сценариев C1–C13 лежат в `src/test/kotlin/lab01/`; архитектурные
правила (чистота домена, направление зависимостей, constructor injection)
проверяет `src/test/kotlin/com/example/shortlink/architecture/HexagonalArchitectureTest.kt`.

> Примечание: JDK 21+. Если `JAVA_HOME` указывает на другую версию, задайте
> `JAVA_HOME` на путь к JDK 21 перед запуском Maven.

# Ссылки
Онбординг-хаб: ii_onboarding_hub

OpenSpec: https://openspec.dev/

OpenCode: https://opencode.ai/docs/
