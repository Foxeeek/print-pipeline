# Progress log

Newest entry first.

## 2026-12-24 (second session) — Conversion %: first stats logic with JUnit tests

- Task: P1-15 Stats: conversion % + JUnit tests — Done
- What works now:
  - Foxeek wrote `service/StatsCalculator.conversionPercent(int salesCount, int viewsCount)`: a plain class (no Spring, no database), returns a `BigDecimal` in percent with 2 decimals, `HALF_UP`; 0 views → `0.00`.
  - Foxeek wrote `service/StatsCalculatorTest`: one `@ParameterizedTest` with 7 `@CsvSource` rows + `zeroViewsGivesZero`. All 13 tests pass.
  - The tests were checked by breaking the code: without the 0-views check 2 runs go red (`1`/`0`, `0`/`0`; Foxeek did it and put the check back); `HALF_DOWN` instead of `HALF_UP` turns `1`/`800` red.
  - The team-lead moved P1-15, P1-16, P1-16b (new: one row per model) and P1-17 to Ready. Phase 1: 16 of 26 tasks done.
- Java learned:
  - `int / int` is always `int`, the decimals are cut off, not rounded: `7 / 2` = 3, `1 / 200` = 0. The type on the left does not help: `double z = 1 / 200` is `0.0`; `1.0 / 200` is `0.005`. (First answer was "a double"; repeat this one.)
  - Round last: `divide(..., 2, HALF_UP)` before `multiply(100)` gave `1.00` for `1`/`200` instead of `0.50`. Multiply first, then divide.
  - `BigDecimal.divide(x)` without rounding throws `ArithmeticException` when the division never ends (2 ÷ 3), and also when dividing by zero.
  - Scale = digits after the point; `MathContext(2)` = 2 significant digits in total (150 became `1.5E+2`).
  - `BigDecimal.equals` compares the number and the scale: `0.5` ≠ `0.50`; `compareTo` compares only the number. `new BigDecimal("0.50")` keeps the zero, `BigDecimal.valueOf(0.50)` loses it.
  - `assertEquals(0.50, bigDecimal)` always fails: `Double` and `BigDecimal` are different classes.
  - `@ParameterizedTest` + `@CsvSource`: each row runs separately, so the first failure does not hide the others; JUnit converts the text to the parameter type (`expected` must be `BigDecimal`, not `int`). Foxeek did not want one method per case, and this is the answer.
  - The same error 7 times is one error: read the first `[ERROR]` with the test name and the line below it.
- English to remember: —
- Next: P1-16 revenue per month. First decide the time zone for months (recommendation: `Europe/Paris`, same clock time as Poland; P1-24 checks whether Cults uses it).

## 2026-12-24 — First Mockito tests: `SyncService` is protected

- Task: P1-14 Mockito test for `SyncService` (new, updated, duplicate) — Done; P1-14b Test `newSaleIsSaved` — Done
- What works now:
  - Foxeek wrote `service/SyncServiceTest` (no Spring, no network, no database): `newCreationIsSaved`, `existingCreationIsUpdated`, `knownSaleIsSkipped`, `newSaleIsSaved`. `mvnw test`: 5 tests, 0 failures.
  - Each test was checked by breaking the service: no `save`, wrong id, views and price swapped, no `updateFrom`, `save` called twice, a new `Creation` saved instead of the found one, known sales not skipped, income and totalTaxed swapped, `+01:00` ignored. Every break turns a test red. Foxeek did "known sales not skipped" himself and put the code back.
- Java learned:
  - A mock is an empty stand-in: it returns what `when` says and remembers its calls. There is no database inside: `save` stores nothing.
  - given / when / then: prepare the mocks, make ONE call to the real service, check what it did. The first version called `save` itself and never called the service, so it could only pass.
  - Mock the dependencies (`CultsClient`, repositories), never the class under test. `verify(service)` gives `NotAMockException`; a missing `@Mock` leaves `null` in the constructor.
  - `Optional.empty()` = "not in the database", so the service creates the object; `Optional.of(existing)` = "found".
  - A green test proves nothing until you see it red: break the code and run it (mutation testing). Foxeek noticed by himself that his green test was not a real check.
  - Use different values in test data (100 and 250, not 123 and 123), or swapped fields stay hidden.
  - `assertSame` checks that it is the same object, `assertEquals` checks the value. `ArgumentCaptor` holds the same object that the service passed, not a copy.
  - `save` looks only at the `@Id` field: `id = null` → INSERT. A new `Creation` with a known `cultsId` would break the UNIQUE constraint (`DataIntegrityViolationException`), not overwrite the row.
  - `10:00+01:00` is `09:00Z`: the local clock is one hour ahead of UTC. In a test, write the expected value by hand.
  - No `@SpringBootTest` in a unit test: it starts the whole app, with the real database and the real Cults API.
- English to remember: —
- Next: Ready is empty. At the next `/start` the team-lead moves tasks to Ready, starting with P1-15 (conversion % + JUnit tests).

## 2026-12-20 (night) — Sales in Postgres: 27 sales, 52.33 € net, no duplicates

- Task: P1-12 Entity `Sale` + repository — Done; P1-13 Sync sales without duplicates — Done
- What works now:
  - Foxeek wrote `entity/Sale` (`Long id`, unique `cultsSaleId`, `Instant createdAt`, nullable `String cultsCreationId`, `int incomeCents`, `int totalTaxedCents`, `currency`; getters only) with a parameter object `entity/SaleDetails`, and `SaleRepository.findAllCultsSaleIds()` (`@Query("select s.cultsSaleId from Sale s")`, returns `List<String>`). Claude wrote D17 (`Instant`; String id instead of `@ManyToOne`).
  - `\d sale`: `created_at` is `timestamp(6) with time zone`, UNIQUE CONSTRAINT on `cults_sale_id`, `cults_creation_id` nullable. `income_cents` and `total_taxed_cents` got NOT NULL by themselves (primitive `int`).
  - `SyncService.syncSales()`: known ids loaded once into a `Set<String>` (`addAll`), `knownIds.add(id)` both checks and remembers, new sales saved, known ones skipped, never updated. Logs "Sales synced: N new, M skipped". `SalesLogRunner` calls it (temporary, removed in P1-20).
  - `SyncResult(created, updated)` → `SyncResult(created, existing)`: one record that is true for both syncs (Foxeek: a second record only for another field name makes no sense).
  - Proof: run 1 "27 new, 0 skipped"; runs 2 and 3 "0 new, 27 skipped"; 27 rows, 27 distinct ids, `sum(income_cents)` = 5233 = 52.33 €; all 27 `cults_creation_id` match a `creation.cults_id` (ready for the stats join). `mvnw test` passes, 0 key hits in the log.
  - `.obsidian/` added to `.gitignore`.
  - Bugs found in review and fixed by Foxeek: DTO field renamed `creation` → `cultsCreationId` (Jackson matches JSON keys, so it would always be `null`); `toString()` on a record instead of `.identifier()`; an empty `HashSet` that ignored the DB ids; then `String.valueOf(ids)` that put the whole list into the set as ONE string.
- Java learned:
  - Pass-by-value: Java copies the reference, not the object; safe without a copy because `Instant` (and `String`) are immutable. A mutable `java.util.Date` would need a defensive copy.
  - `Instant` vs `OffsetDateTime`: the moment is the same, only the offset changes; Postgres `timestamptz` keeps UTC and drops `+01:00`, so an `OffsetDateTime` comes back with another offset and `equals` says `false`. The time zone is chosen once, for the monthly stats (P1-16).
  - Entity rules: no DTO types as fields (Hibernate cannot map a record that is not `@Embeddable`); `Long` getter, because unboxing a `null` id throws `NullPointerException`; getter names follow field names (JavaBeans).
  - A derived query needs a real field (`findByCultsId` on `Sale` fails at startup); JPQL uses entity and field names, not table and column names. A list query returns an empty list, never `null`, so no `Optional<List<...>>`.
  - `HashSet` vs `List`: `contains` is O(1) on average (hash → bucket → `equals`) vs O(n). `Set.add` returns `false` for a duplicate. `addAll(collection)` adds each element; `String.valueOf(list)` makes one string.
  - `equals`/`hashCode`: `Object` compares references, so two `Sale` objects for the same sale are different in a `HashSet`; `String` overrides both by content. Contract: equal objects must have the same hash code; overriding only `equals` still breaks `HashSet`.
  - Null-safe mapping with the ternary operator: `x == null ? null : x.identifier()`.
- English to remember: —
- Next: P1-14 Mockito test for `SyncService` (new, updated, duplicate). Ready has only P1-14 now: the team-lead moves the next tasks to Ready at the next `/start`.

## 2026-12-20 — Sync creations: my 5 models live in Postgres

- Task: P1-11 Sync creations into the database (insert new, update existing) — Done
- What works now:
  - `service/SyncService.syncCreations()`: for each `CreationDto` → private `syncCreation(dto)`: map DTO → `CreationDetails` once → `findByCultsId(...).orElseGet(() -> new Creation(cultsId, details))` → `isNew = getId() == null` (before `save`) → `entity.updateFrom(details)` → `save`. Logs "Creations synced: N new, M updated" itself and returns `dto/SyncResult(created, updated)`. `CreationsLogRunner` only calls it.
  - `entity/CreationDetails` (record: name, slug, viewsCount, priceCents, currency) is a parameter object. `Creation(cultsId, details)` and `updateFrom(details)` both call one `private apply(details)`, so the field list exists once and the constructor still builds a complete object. It lives in `entity`, not `dto`: the entity still imports nothing from `dto`.
  - `Creation.updateFrom(details)`: one method for the fields that can change; no setters, `cultsId` and `id` never change.
  - `CreationDto` compact constructor: `price == null` (free model) → `new MoneyDto(0, "EUR")`, handled once at the API edge.
  - Proof: empty table → "5 new, 0 updated" (5 × INSERT), rows = 5; run 2 → "0 new, 5 updated", rows = 5; id 3 with `views_count = 0` → back to 3201. `mvnw test` passes ("0 new, 0 updated").
- Java learned:
  - `Optional`: `orElse(x)` always computes `x`; `orElseGet(() -> x)` takes a lambda and runs it only when empty. `orElseGet(false)` / `orElseGet(new ...)` do not compile: it needs a `Supplier`.
  - `save` = INSERT when `id` is `null`, UPDATE when it has an id, and it writes the entity's current fields. Without `updateFrom` the found entity kept its old values.
  - Encapsulation / "tell, don't ask": the service decides *when* to update, the entity decides *how* and *what* may change. A `private` field can be changed by any method inside its own class.
  - Service layer: one class per job (client = Cults, repository = DB, service = business rule "DB matches Cults"); reusable from the runner, `@Scheduled` and a button; testable with mocks.
  - Record compact constructor (`public CreationDto { ... }`) runs during JSON parsing and can fix values before they reach the fields.
  - `Map<String, Integer>` as a result: a typo in a key ("Created" vs "Creation") gave a silent `null`. A small record (`SyncResult`) turns it into a compile error.
  - `@Service` without a constructor leaves the fields `null` (no injection).
  - Log where the action happens (the service), return a value for the caller (tests, UI). Dependencies point down: runner → service → repository, never back (an IDE auto-import of the runner into the service was removed).
  - Refactoring: extract method (GPT's idea, Foxeek explained it); then 3 ways to remove the duplicated field list (small constructor + `updateFrom` / full constructor calling `updateFrom` / parameter object) — Foxeek chose the parameter object. Invariant = a rule that is always true for an object ("a creation always has a name"); YAGNI; a public method called from a constructor can be overridden by a subclass, a `private` one cannot. Trade-offs a reviewer will ask about: one SELECT per model (N+1, fixed for sales in P1-13), no `@Transactional` (fine, the sync is idempotent).
- English to remember: —
- Next: P1-12 Entity `Sale` + repository.

## 2026-12-14 (night) — First table: `creation` in Postgres; CAD moves to Sculta (D15)

- Task: P1-10 Entity `Creation` + repository; Hibernate creates the table (D16) — Done
- What works now:
  - Foxeek wrote `entity/Creation` (`@Entity`, `Long id` with `IDENTITY`, `cultsId` unique + not null, `name`, `slug`, `viewsCount`, `priceCents`, `currency`; `protected` no-args constructor, one public constructor without `id`, getters only), `repository/CreationRepository` (`JpaRepository<Creation, Long>` + `findByCultsId`), and `spring.jpa.hibernate.ddl-auto: update`. Claude wrote D16.
  - `\d creation` in Postgres: 7 columns (`cults_id`, `views_count`, `price_cents` … snake_case from camelCase) and a UNIQUE CONSTRAINT on `cults_id`. `mvnw test` passes on H2. App: 5 creations / 27 sales.
  - Foxeek moved the temporary runners into package `logging`. A stale `SalesLogRunner.class` in `target/` then gave `ConflictingBeanDefinitionException` → fixed with `mvnw clean`.
  - The team-lead split the old P1-10 … P1-13 into one entity per task; Ready = P1-11 … P1-14. Phase 1 now has 24 tasks.
  - D15 (earlier today): CAD in Sculta instead of Fusion 360; CLAUDE.md, ROADMAP and the cad-engineer agent updated.
- Java learned:
  - A JPA entity is a class: Hibernate first calls the no-args constructor, then fills the fields from the row; record fields are final.
  - Do not make entity fields `final`: a `final` field must be set in every constructor. To protect `cultsId`, simply give it no setter.
  - `Long` (wrapper) vs `long`: `null` id = "not saved yet". The database makes the id (`IDENTITY`), so the constructor does not take it.
  - YAML nesting is indentation: `hibernate:` at the wrong level became `spring.hibernate…`, which Spring ignores without an error.
  - A Spring Data repository is only an interface; Spring generates the query from the method name (`findByCultsId`). It saves and finds objects, it does not fill their fields; the DTO → entity mapping goes into the sync service (P1-11).
- English to remember: —
- Next: P1-11 Sync creations into the database (insert new, update existing).

## 2026-12-14 (evening) — Docker runs on the PC, Postgres 18 for development

- Task: P1-08 Docker Desktop on the PC — Done; P1-09 Postgres for development — Done
- What works now:
  - Docker Desktop was already installed: WSL2 is the default, Docker 29.3.0 (Client + Server), Compose v5.1.0, `hello-world` works.
  - `compose.yaml`: one service `postgres:18` (18.7), named volume `pgdata`, port `127.0.0.1:5432` only, healthcheck. `docker compose up -d` → `Up (healthy)`.
  - AVX check for `postgres:18`: official Debian 13 amd64 build, compiled for the baseline x86-64 CPU (no AVX needed); PostgreSQL checks the CPU at run time before it uses AVX-512 code paths. Final proof on the server in P1-21.
  - DB name, user and a random password in `.env` (never shown); names in `.env.example`.
  - `pom.xml`: `starter-data-jpa`, `postgresql` (runtime), `h2` (test). `application.yml`: `spring.datasource.*` from `.env`, `open-in-view: false`.
  - App start: `HikariPool-1 - Start completed`, `Database version: 18.7`, still 5 creations / 27 sales. 0 password and 0 key hits in the log.
  - D14: the context test uses H2 in memory (`@ActiveProfiles("test")`), so `mvnw test` needs no Docker.
- Java learned:
  - Auto-configuration: `@ConditionalOnClass` (the library is on the classpath) + `@ConditionalOnMissingBean` (I did not define the bean myself) → Spring creates the `DataSource`; `spring.datasource.*` configures it. `--debug` prints the Condition Evaluation Report.
  - Docker words: image = packed program; container = a running image; volume = data that survives `docker compose down`.
- English to remember: —
- Next: P1-10 Entities `Creation` and `Sale` + repositories. Ready is empty now: the team-lead moves the next tasks to Ready at the next `/start`.

## 2026-12-14 — Paging: all pages of creations and sales

- Task: P1-07 Paging: fetch all pages of creations and sales — Done
- What works now:
  - `fetchMyCreations()` and `fetchMySales()` read every page: `$limit`/`$offset` as GraphQL variables, `PAGE_SIZE = 100` (one constant), `do-while` with `offset += PAGE_SIZE`, stop at `total` or on an empty page. One log line per page.
  - Proof with page size 5 and 1: 5 creations, 27 sales, 52.33 EUR (same as P1-06). Back at 100: 1 request each, same numbers. `mvnw test` passes; 0 key and 0 `Authorization` hits in the run log.
  - Foxeek wrote all of it (no page DTO: `executeSync()` + `response.field("...total")` and `response.field("...results")`).
- Java learned:
  - Pass-by-value: a method gets a copy of the reference. `add` changes the shared list; `list = new ...` changes only the local copy (warm-up: `[A]`).
  - `offset++` with page size 2 gave 53 sales / 101.95 EUR: overlapping pages, no error. The step must equal the page size → `offset += PAGE_SIZE`, not a magic number `2`.
  - GraphQL variables: declare in the first line (`query MySales($limit: Int, $offset: Int)`), use in the field (`salesBatch(limit: $limit, ...)`). Mixing the two gives an error.
  - `do-while` runs the body once before the check; a variable used in `while (...)` must be declared before `do`.
  - Constants: `private static final int PAGE_SIZE` at class level, UPPER_CASE.
- English to remember: —
- Next: P1-08 Docker Desktop on the PC.

## 2026-12-13 (late) — My 27 sales and 52.33 € net income in the log

- Task: P1-06 Fetch my sales and log them — Done
- What works now:
  - On start, the app logs "Found 27 sales" and "Total net income 52.33 EUR". 27 = Cults dashboard (Foxeek checked); 52.33 = P1-02 baseline.
  - Foxeek wrote: `dto/SaleDto` (`id`, `createdAt` as `OffsetDateTime`, `creation`, `income`, `totalTaxed`), `dto/SaleCreationDto` (only `identifier`), `CultsClient.fetchMySales()` (`retrieveSync("myself.salesBatch.results")`), and the temporary `SalesLogRunner` (removed in P1-19).
  - Money: cents summed in a `long`, turned into `BigDecimal.valueOf(total, 2)` once for the log. 0 `double`/`float` in `src`. All 27 sales are EUR.
  - `mvnw test` passes (mock: "Found 0 sales", "0.00 EUR"). 0 key hits and 0 `Authorization` hits in the run log.
  - The team-lead moved P1-06 … P1-09 to Ready with full acceptance criteria.
- Java learned:
  - `double` is binary: 0.1 has no exact value, `0.1 + 0.2` = `0.30000000000000004`. For money: whole cents or `BigDecimal`. `BigDecimal` keeps its scale: `valueOf(5010, 2)` → `50.10` (a `double` shows `50.1`).
  - `BigDecimal.valueOf(x / 100)` does not help: the division already happened in `double`.
  - Record **type** vs **component name**: Jackson matches only the component name to the JSON key (`SaleCreationDto creation`). The type name is for Java only. A wrong name gives `null`, not an error (same trap as `viewCount` in P1-05).
  - `OffsetDateTime` for a time with a zone offset; `LocalDate` cannot parse `...T14:03:00+01:00`.
  - A `CommandLineRunner` runs only if it is a bean (`@Component`). Class names are UpperCamelCase.
  - Copy-paste check: the `retrieveSync` path must match the query (`salesBatch`, not `creationsBatch`).
- English to remember: —
- Next: P1-07 Paging: fetch all pages of creations and sales.

## 2026-12-13 (evening) — First real data in Java: my 5 creations in the log

- Task: P1-05 First real data: log my creations from the API — Done
- What works now:
  - On start, the app calls Cults and logs "Found 5 creations" + the 5 names. 5 = Cults dashboard (Foxeek checked).
  - Foxeek wrote: `dto/CreationDto` + `dto/MoneyDto` (records), `client/CultsClient.fetchMyCreations()` (`document` → `retrieveSync("myself.creationsBatch.results")` → `toEntityList(CreationDto.class)`), and the temporary `CreationsLogRunner` (removed in P1-19).
  - Claude wrote: `client/CultsProperties` (`@ConfigurationProperties("cults")`, `toString()` hides the key) and `client/CultsClientConfig` (the `HttpSyncGraphQlClient` bean with Basic auth).
  - The context test uses `@MockitoBean CultsClient`, so `mvnw test` never calls the real API ("Found 0 creations" in the test log).
  - Key check: 0 key hits and 0 `Authorization` hits in the run log and in `src`.
  - D13: chat in Ukrainian with English terms; code, commits and docs stay in English. CLAUDE.md, java-tutor, team-lead, `/start`, `/wrap` updated.
- Java learned:
  - Record component name = JSON key, letter for letter. A wrong name (`viewCount`) gives no error, only an empty value (0). Nullable GraphQL field → reference type.
  - Packages group classes by role, not by size (`dto`, `client`, later `entity`). DTO ≠ entity.
  - `@Component` + constructor injection; `CommandLineRunner` runs once after start; SLF4J `{}` placeholders.
  - `retrieve` = reactive (`Mono`), `retrieveSync` = blocking; `toEntity` = one object, `toEntityList` = list.
  - Type erasure: the type in `< >` is erased after compilation, so `List<CreationDto>.class` does not exist → pass `CreationDto.class`.
  - Mock = fake object with the same methods; returns empty defaults. `@MockitoBean` swaps a real bean for a mock in a Spring test.
  - Check the import package: the IDE offered `@ClientEndpoint` (WebSocket) and `Mono.when` (Reactor) by mistake.
- English to remember:
  - "I stack on step 4" → "I'm stuck on step 4"
  - "in witch package create this class?" → "in which package should I create this class?"
  - "done, check again please" → "Done. Please check again."
- Next: P1-06 Fetch my sales and log them. Ready is empty now: the team-lead moves P1-06 … P1-09 to Ready at the next `/start`.

## 2026-12-13 — GraphQL client chosen, Spring Boot app starts

- Task: P1-03 Choose the GraphQL client (D12) — Done; P1-04 Spring Boot skeleton that starts — Done
- What works now:
  - D12: we use `HttpSyncGraphQlClient` from `spring-graphql`, built on a `RestClient` with Basic auth. Main reason: GraphQL sends errors with HTTP 200, and this client handles `errors` for us.
  - Spring Boot **4.2.0** app (Java 21, package `com.foxeek.printpipeline`). Maven wrapper 3.3.4 → Maven 3.9.16 (no Maven install needed). Dependencies: `starter-webmvc`, `starter-restclient`, `spring-graphql`, `starter-test`. No JPA yet.
  - `application.yml` reads `CULTS_USERNAME` / `CULTS_API_KEY` from `.env` (`optional:file:.env[.properties]`). No key in any file; 0 key hits in the run log.
  - `.\mvnw.cmd test` passes (1 context test). `.\mvnw.cmd spring-boot:run` starts on port 8080 in ~1.4 s. Foxeek ran both on the PC.
  - Mockito is loaded as a Java agent in surefire (no JDK warning). `mvnw` is executable in git and keeps LF endings (`.gitattributes`) for the Linux server.
- Java learned:
  - Type erasure: `List<CreationDto>.class` does not exist, because generic types are erased at runtime.
  - Both GraphQL clients do the same under the hood: one POST with the query as JSON; the answer is JSON with `data` and `errors`.
  - `@SpringBootApplication` = `@EnableAutoConfiguration` + `@ComponentScan` + `@SpringBootConfiguration`. Component scan looks only in the main class's package and its sub-packages.
- English to remember:
  - "I return from 1 week pause, what heppand" → "I'm back after a one-week break. What happened?"
  - "I don't know what write" → "I don't know what to write"
  - "what you wait in D12 ?" → "What do you expect in D12?"
- Next: P1-05 First real data: log my creations from the API. (Only 1 task in Ready now: the team-lead should move P1-06 … P1-09 to Ready at the next `/start`.)

## 2026-12-08 — First real data from the Cults API

- Task: P1-02 Try two queries by hand: my creations and my sales — Done
- What works now: Foxeek wrote both queries from the schema; they are saved in `docs/cults-queries.graphql` (queries only, no results, no buyer data). Query 1: 5 creations with `identifier`, name, slug, `viewsCount`, price. Query 2: 27 sales (= baseline) with `createdAt`, `creation.identifier`, `income`, `totalTaxed`.
  - Paging: `limit` 1–100 + `offset`; `total` = all items. 5 creations and 27 sales fit in one page.
  - `income` = net (what Foxeek gets); Cults keeps 20% of the price, VAT on top. Checked on 2 sales on the Cults dashboard (2.71 € and 1.60 €). Decision D11.
  - Real income: 52.33 € net (buyers paid 67.21 €) in ~12.5 months ≈ 4.2 €/month, a bit below the 5 €/month baseline.
  - Ids are Base64 Strings (`Creation/123`), not numbers. `createdAt` has a time zone offset. `Sale.creation` can be null.
- Java learned: — (no Java). GraphQL: a query is a path through the schema; selection set (no `SELECT *`); arguments; an object field (`Money`) needs its own `{ }`; avoid `@deprecated` fields; money as cents (Int), not Float.
- English to remember:
  - "to make that i must to create new package?" → "To do that, do I need to create a new package?"
  - "I must to create" → "I must create" (no "to" after *must*)
  - "Що тут взагалі відбувається…" → "What is going on here? What should I do? I'm confused."
- Next: P1-03 Choose the GraphQL client (D12).

## 2026-12-08 — Phase 1 planned, Cults schema saved

- Task: P1-01 Save the Cults GraphQL schema — Done
- What works now: the team-lead split Phase 1 into 22 tasks (P1-01 … P1-22). 4 tasks are Ready now (P1-02 … P1-05). The plan is to finish by the end of January 2027. Introspection works (HTTP 200, 77 types). The schema is saved as SDL in `docs/cults-schema.graphql`: 0 key hits, and the raw JSON stays outside the repo.
- Found in the schema:
  - my creations = `myself → creationsBatch`; my sales = `myself → salesBatch`
  - both use paging: `limit` (1–100, default 15) + `offset`
  - `me` and `User.salesBatch` are deprecated → use `myself`
  - mutations `createCreation` / `updateCreation` exist → good news for Phase 7 (publish listings through the API)
- Java learned: — (no Java today). GraphQL basics: introspection, the schema is the "menu" of the API, `field: Type`, `!` = never null, `[X]` = list, arguments with default values, `@deprecated`.
- English to remember: no mistakes today. Useful phrase: "I want to do at least a little before bed."
- Next: P1-02 Try two queries by hand: my creations and my sales.

## 2026-12-07 — Phase 0 done, new roadmap

- Task: P0-01 Generate the Cults API key — Done; P0-03 Repo on GitHub + first `/start` and `/wrap` — Done. **Phase 0 is done.**
- What works now: Cults username and key are in `.env` (filled, not tracked). Old PR #1 (cloud-sessions plan) closed. Roadmap reordered to 8 phases (D10): Sales Tracker, Agent Chats, Model Catalog + price calculator, Shop, Marketing Content, Social, Cults Listing Generator, CAD Orchestration. Finish each phase before the next. No Allegro. Shop takes orders only, no online payment (idea in Parking lot). CLAUDE.md lists the 8 parts.
- Java learned: —
- English to remember: —
- Next: Phase 1 — the team-lead splits it into tasks at the next `/start` (first: explore the Cults GraphQL schema).

## 2026-12-07 — PC setup (SETUP.md)

- Task: P0-02 Tools on the Windows PC — Done; P0-03 Repo on GitHub — In progress; P0-01 Cults key — Ready
- What works now: git 2.55, Java 21 and gh 2.106.1 on the PC; gh logged in as Foxeeek, and git pushes through gh. `.env` exists with empty values and is git-ignored.
- Repo: `Foxeeek/print-pipeline` (private) already existed with the morning version (Java 17, server as main place). The current files were committed on top of it (no force push), so the old history stays.
- Open: PR #1 (branch `claude/jolly-goodall-qhcu03`, "Move main AI sessions to Claude Code cloud sessions") conflicts with D8/D9. Foxeek decides: close it or keep it.
- Lesson: `gh auth login --web` in a terminal tab waits for Enter before it checks the browser approval; the device code expires after ~15 min.
- Java learned: —
- English to remember: —
- Next: P0-01 (Cults key into `.env`), then `/wrap` to finish P0-03.

## 2026-12-06 (afternoon) — server check

- Task: set up the server — partly done, then plan changed
- Found: the server runs **Debian 13** with **Java 21**, Maven, git, tmux, Docker and gh already installed.
- Found: Claude Code works there only as **v2.0.0** with `--model claude-sonnet-5-5`. Update to 2.1.x crashed ("Illegal instruction", CPU has no AVX) and was rolled back. Remote Control is not possible.
- Decision: we work from the Windows PC (D8). The server only runs the app. Agent chats from the phone become Phase 2 (D9).
- Next: P0-01, P0-02, P0-03 on the PC.

## 2026-12-06 (morning) — project created

- What works now: repo with the AI team (team-lead, java-tutor, cad-engineer, listing-writer), roadmap, backlog, model list.
- Baseline (Cults3D, Nov 2025 – Dec 2026): 27 sales in ~12.5 months, ≈5 €/month. Best sellers: Aqara G5 Pro bracket (16 sales), 10-slot Phone Farm rack (10 sales).
- Goal: ~100 €/month in 9–12 months.
- English to remember: "I'm at work" (not "on work"); "I don't have any experience" (not "I no have"); "that's all I know" (not "it's all what I know").
