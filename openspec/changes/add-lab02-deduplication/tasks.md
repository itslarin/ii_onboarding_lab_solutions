# Tasks: add-lab02-deduplication

## 1. Хранилище: атомарный get-or-create

- [x] 1.1 Добавить в `LinkRepository` индекс `byUrl` (ConcurrentHashMap<String, Link>) и метод `getOrCreate(longUrl: String, factory: () -> Link): Link` на `computeIfAbsent` с записью в `byCode` внутри лямбды; зафиксировать инвариант комментарием (единственная точка записи — лямбда). Проверить: компиляция `mvn clean compile`.
- [x] 1.2 Перенести генерацию уникального кода (`generateUniqueLink`) в factory-путь: `LinkService` передаёт factory в `getOrCreate`. Проверить: компиляция, тесты `mvn test -Dtest.tags=lab01` — зелёные (кроме C13-сценария, если он падает — это ожидаемо, контракт изменился). Commit.

## 2. Сервис: sealed-результат

- [x] 2.1 Создать sealed-тип `CreateResult` (Created/Existing) в пакете `link`; переименовать `LinkService.create()` → `shorten()`, возвращающий `CreateResult`: Created, если ключ отсутствовал в `byUrl`, Existing — если был. Проверить: компиляция. Commit.
- [x] 2.2 Обновить логирование: различать «created» и «deduplicated» в сообщении SLF4J. Проверить: запуск `mvn spring-boot:run`, два одинаковых POST — в логе разные сообщения. Commit.

## 3. Контроллер: 201 vs 200

- [x] 3.1 В `LinkController` обработать результат через exhaustive `when`: Created → `201 Created` + `Location: /{shortCode}`; Existing → `200 OK` без `Location`. Тело — `LinkResponse` в обоих случаях. Проверить: тесты lab02 C1–C11 проходят (`mvn test -Dtest.tags=lab02`). Commit.

## 4. Верификация

- [x] 4.1 Полный прогон: `mvn test -Dtest.tags=lab02` — все 15 сценариев C1–C15 зелёные. Commit (если остались изменения).
- [x] 4.2 Регресс lab01: `mvn test -Dtest.tags=lab01` — тесты зелёные, кроме сценариев, зафиксированных в delta spec как изменённые (дедупликация). Расхождение сверить с delta spec: если падающий сценарий lab01 противоречит новому контракту — обновить тест lab01 по новой спеке; если нет — фиксировать причину. Commit.
- [x] 4.3 Полная сборка `mvn clean package` — зелёная. Commit.

## Workflow follow-up

- Завершить изменение после ревью: `/opsx-archive` (delta sync → main spec `short-links`).
