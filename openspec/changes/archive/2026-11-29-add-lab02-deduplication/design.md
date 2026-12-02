# Design: add-lab02-deduplication

## Context

Реализация lab01 (см. proposal.md — Why): `LinkRepository` — один
`ConcurrentHashMap<String, Link>`, ключ `shortCode`; `LinkService.create()`
всегда генерирует новый код и сохраняет; контроллер всегда отвечает `201`.
Дедупликация требует второго индекса и различения двух исходов создания.
Ограничения проекта: in-memory хранение, без новых зависимостей, Kotlin
Coding Conventions, constructor injection, DTO отдельно от домена.

## Goals / Non-Goals

**Goals:**
- Атомарная дедупликация: один `longUrl` — один `shortCode`, в том числе под
  параллельными одинаковыми POST (без видимого нарушения контракта).
- Сохранение порядка проверок: валидация до поиска (сценарий C11 спеки).
- Минимальный дифф: три класса (`LinkRepository`, `LinkService`,
  `LinkController`), ноль новых зависимостей.

**Non-Goals:**
- Персистентность, нормализация URL, статистика, конкурентные бенчмарки
  (см. proposal.md — Out of Scope).
- Смена модели домена: `Link`, DTO и формат ошибок остаются как есть.

## Decisions

### D1. Хранилище: два индекса на `ConcurrentHashMap`, атомарность через `computeIfAbsent` на `byUrl`

```
LinkRepository
  byCode: ConcurrentHashMap<String, Link>   (существующий)
  byUrl:  ConcurrentHashMap<String, Link>   (новый)

  fun getOrCreate(longUrl, factory: () -> Link): Link =
      byUrl.computeIfAbsent(longUrl) { url ->
          val link = factory()          // генерация кода внутри лямбды
          byCode[link.shortCode] = link // запись в byCode внутри лямбды
          link
      }
```

Альтернативы и почему отвергнуты:
- **Один map + линейный скан по значениям**: O(n) на POST и гонка check-then-act
  между потоками; не масштабируется и учитывает антипаттерн.
- **Guava HashBiMap**: готовый инвариант 1:1, но (а) новая зависимость ради
  одного класса, (б) нет атомарного get-or-create — даже
  `synchronizedBiMap` атомарен на каждом вызове отдельно, а не на
  последовательности `get`→`put`, (в) BiMap — это `String↔String`, а домен —
  `Link`; два индекса одной сущности честнее модели.
- **In-memory H2 + JPA**: UNIQUE-констрейнт решил бы гонку изящно, но
  persистентность — отдельная будущая лаба (proposal Out of Scope), и
  инфраструктурный шум (pom, config, entity-маппинг) утопил бы учебную точку
  lab02 — изменение контракта и порядка проверок.

Инвариант согласованности: запись в `byCode` происходит **только внутри**
`computeIfAbsent` на `byUrl` — единственный writer на ключ. Фиксируется
комментарием в `LinkRepository`.

### D2. Результат создания: sealed-тип `CreateResult` вместо `Boolean`/`Pair`

```
sealed interface CreateResult {
    data class Created(val link: Link) : CreateResult
    data class Existing(val link: Link) : CreateResult
}
```

Контроллер различает исходы через exhaustive `when` без `else`: компилятор
заставляет обработать обе ветки. Альтернативы: `Pair<Boolean, LinkResponse>`
(нечитаемо), обёртка с `created: Boolean` (флаг легко проигнорировать молча —
получим 201 на существующую ссылку), исключение для «existing» (управление
потоком через исключения — антипаттерн). Тело ответа (`LinkResponse`) не
меняется — для 201 и 200 оно одинаковое.

### D3. Атомарная хореография — в репозитории, не в сервисе

Наивная оркестрация в сервисе (`findByLongUrl(url) ?: createAndSave(url)`)
восстанавливает гонку на стыке двух вызовов. Примитив get-or-create поэтому
живёт целиком в `LinkRepository` (D1); сервис только валидирует и вызывает его,
передавая factory. Генерация кода с обработкой коллизий (`generateUniqueLink`)
переезжает в factory внутри лямбды.

```
POST /links
  --> LinkController.shorten
        --> LinkService.shorten(longUrl)
              validate(longUrl)                    <- до поиска (C11)
              repository.getOrCreate(longUrl) {
                  generateUniqueLink(longUrl)      <- генерация внутри атомарного блока
              }
              --> CreateResult.Created | Existing   <- по факту, был ли ключ в byUrl
        --> when (result)
              Created  -> 201 + Location
              Existing -> 200
```

### D4. Именование и мелочи контракта

- `LinkService.create()` → `shorten(longUrl)`: метод теперь может не создавать,
  а находить; POST /links семантически стал upsert.
- `Location` header — только на `201` (на `200` семантически избыточен; тесты
  lab02 его на POST не проверяют).
- Логирование: SLF4J, различать «created» и «deduplicated» в сообщении.

## Risks / Trade-offs

- [Лямбда в `computeIfAbsent` генерирует код и пишет в второй map — тяжеловатый
  колбэк] → Колбэк выполняется редко (только новые URL); документы JDK
  гарантируют однократное выполнение на ключ; короткий и идемпотентный по
  эффекту — приемлемо. Альтернатива (synchronized-блок) грубее и менее
  идиоматична.
- [Два map теоретически могут рассинхронизироваться при будущих правках] →
  Единственная точка записи — лямбда в `getOrCreate`; инвариант документируется
  комментарием в `LinkRepository`; сценарий C2/C3 тестов ловит нарушение.
- [Точные совпадения без нормализации — UX-шум] → Осознанное требование лабы
  (побайтовое сравнение); нормализация — Out of Scope, вернётся в будущей лабе.
- [Память: дублирование ссылок в двух индексах] → O(n) записей на `Link`,
  ссылки разделяются — для учебных объёмов незначимо.

## Migration Plan

Развёртывание не требуется (in-memory, единый процесс). Порядок внедрения —
см. tasks.md: репозиторий → сервис → контроллер; после каждого шага проект
остаётся компилируемым. Откат — git revert (см. proposal.md — Rollback Plan).

## Open Questions

Нет. Все решения зафиксированы в процессе исследования (эксплор-сессия перед
этим change): Guava/H2 отвергнуты, примитив и тип результата выбраны.
