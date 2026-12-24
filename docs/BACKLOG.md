# Backlog

Statuses: Ready | In progress | Done | Blocked. Max 5 tasks in Ready. Every task ≤30 min.

## Phase 0 — Setup

### P0-01 Generate the Cults API key
Status: Done (2026-12-07)
Why: every API call needs it.
Acceptance criteria:
- [x] Key generated in Cults → Settings → API
- [x] Saved in a password manager (Foxeek confirmed)
- [x] Username and key written into `.env` (file is NOT committed; checked: both filled, not tracked)
Java practice: none (setup).
Size: S

### P0-02 Tools on the Windows PC
Status: Done (2026-12-07)
Why: we write and test the code on the PC.
Acceptance criteria:
- [x] `git --version` works (2.55)
- [x] `gh --version` works and `gh auth status` shows logged in (gh 2.106.1, account Foxeeek)
- [x] `java -version` shows 21 (Temurin 21.0.12)
Java practice: none (setup).
Size: S

### P0-03 Repo on GitHub + first `/start` and `/wrap`
Status: Done (2026-12-07)
Why: GitHub connects the PC and the server; check that the AI team works.
Acceptance criteria:
- [x] Private repo `print-pipeline` on GitHub with the first commit (Foxeeek/print-pipeline)
- [x] `/start` shows today's task
- [x] `/wrap` adds an entry to docs/PROGRESS.md, commits and pushes
Java practice: none (setup).
Size: S

## Phase 1 — Sales Tracker

Plan: 26 tasks (P1-01 … P1-24, plus P1-14b and P1-16b). On 2026-12-14 the old P1-10 was split in two (one entity per task) and a Flyway task was added (D16). On 2026-12-24: 16 done, 10 left (9 of them need Foxeek). Foxeek's tasks have taken 1–2 evenings each (P1-06, P1-07), so plan 9–18 evenings: the **end of January 2027** holds only if the holidays stop the work for no more than a week. Claude-only tasks (P1-01, P1-04, P1-22) are fast. If a task goes over 30 min, stop, write down what is done, and split it.
Order: API first (see real data early) → database (one table, then fill it, then the next) → stats logic with tests → web page → daily sync → server.
Who writes what (D2): Claude = build files, config, Docker, DTOs, repository interfaces, skeletons with TODOs. Foxeek = domain classes (entities), services, business rules, and their tests.

### P1-01 Save the Cults GraphQL schema
Status: Done (2026-12-08)
Why: we must not guess field names; the schema is the source of truth.
Who: Claude runs the introspection and saves the file. Foxeek reads the file and finds two fields (5 min).
Acceptance criteria:
- [x] Introspection query sent to `https://cults3d.com/graphql` with HTTP Basic (Cults username + API key) (HTTP 200, 77 types)
- [x] The key is read from `.env` by a small script in Claude's scratchpad. It never appears in a command, an output, the chat, or a committed file (checked: 0 hits in the schema file)
- [x] Schema saved as SDL (readable GraphQL types) in `docs/cults-schema.graphql`. First line is a comment: date + how it was made
- [x] The raw JSON answer is not committed (it stays in Claude's scratchpad)
- [x] Foxeek finds in the file the field for "my creations" and the field for "my sales" (names go into the PROGRESS entry at `/wrap`): `myself → creationsBatch` and `myself → salesBatch`
- [x] If introspection is turned off on Cults: Status → Blocked, use the Cults API docs page instead, and tell the team-lead (not needed: introspection works)
Note: JSON → SDL needs a small tool (e.g. the `graphql` npm package or Python `graphql-core`). Check first what is installed on the PC.
Java practice: none (setup). New word: *introspection* = asking a GraphQL API to describe its own types and fields.
Size: S (≤30 min)

### P1-02 Try two queries by hand: my creations and my sales
Status: Done (2026-12-08)
Why: check that the API really gives views and sales before we write any Java.
Who: Foxeek writes the two queries from the schema. Claude runs them (key read from `.env`, same rule as P1-01) and shows the results.
Acceptance criteria:
- [x] Query 1 "my creations" returns for each model: Cults id, name, URL or slug, price, views (HTTP 200, 5 creations)
- [x] Query 2 "my sales" returns for each sale: id, date, which model, amount, currency (HTTP 200, 27 sales = baseline)
- [x] Answered: is there paging (limit/offset or cursor)? What is the max page size? (`limit` 1–100 + `offset`; `total` = all items)
- [x] Answered: is the amount what Foxeek gets (net) or what the buyer pays (gross)? Checked with 2 sales on the Cults dashboard (`income` = net, matches; `totalTaxed` = gross; see D11)
- [x] Both queries saved in `docs/cults-queries.graphql` (queries only, no results). No buyer names or emails anywhere in the repo
- [x] If the API has no views per model or no sale dates: Status → Blocked, and the team-lead changes the plan (not needed: both exist)
Java practice: none (GraphQL). Learn: query, field, argument, paging.
Size: S (≤30 min)

### P1-03 Choose the GraphQL client (D12)
Status: Done (2026-12-13)
Why: CLAUDE.md says we pick it with the java-tutor in Phase 1; every API task depends on it.
Who: Foxeek with the java-tutor. Foxeek writes D12 in his own words; Claude checks facts and English.
Acceptance criteria:
- [x] Compared 2 options: (A) Spring for GraphQL `HttpSyncGraphQlClient` (synchronous, built on `RestClient`, no WebFlux) vs (B) plain Spring `RestClient` that POSTs `{"query": ..., "variables": ...}` and maps the JSON to records
- [x] Compared on 4 points: extra dependencies, how Basic auth is set, how the response becomes Java records, how easy it is to test
- [x] Foxeek can say in 2 sentences what both do under the hood (one HTTP POST with JSON): "Both send a POST request with the query as JSON. It returns JSON with data and errors."
- [x] D12 written in `docs/DECISIONS.md`: the choice + why (2–3 lines) (Foxeek chose A for the reason "it handles GraphQL errors for me"; he started the D12 template, Claude filled it in from his chat answers)
Java practice: Spring — what a "starter" dependency is, and how the client becomes a bean that Spring injects (dependency injection).
Size: S (≤30 min)

### P1-04 Spring Boot skeleton that starts
Status: Done (2026-12-13)
Why: we need a running app before any feature.
Who: Claude writes the build files and config (allowed by CLAUDE.md): `pom.xml`, Maven wrapper, main class, `application.yml`, one context test. Foxeek runs it and answers the check question.
Acceptance criteria:
- [x] Java 21, Spring Boot latest stable, Maven wrapper (`mvnw`, `mvnw.cmd`) (Boot 4.2.0, wrapper 3.3.4 → Maven 3.9.16; `mvnw` is executable in git and has LF line endings via `.gitattributes`)
- [x] Dependencies now: Web, the GraphQL client from D12, Test. No JPA yet (it needs a database; it comes in P1-09) (`starter-webmvc`, `starter-restclient`, `spring-graphql`, `starter-test`; Mockito loaded as a Java agent, so no JDK warning)
- [x] `application.yml` gets `CULTS_USERNAME` and `CULTS_API_KEY` from `.env` (e.g. `spring.config.import: optional:file:.env[.properties]`). No key in any committed file
- [x] `.\mvnw.cmd test` passes on the PC (Claude ran it: 1 test, 0 failures)
- [x] `.\mvnw.cmd spring-boot:run` starts on port 8080 with no errors (Claude ran it: started in 1.4 s, `/` gives 404 as expected, 0 key hits in the log)
- [x] `target/` is in `.gitignore`
- [x] Foxeek runs both commands himself on the PC (both worked)
- [x] Foxeek explains in chat what `@SpringBootApplication` turns on (3 things): "auto-configuration, component scan, and configuration"
Java practice: Spring Boot basics — what `@SpringBootApplication` does and how Spring finds your classes (component scan).
Size: S (≤30 min)

### P1-05 First real data: log my creations from the API
Status: Done (2026-12-13)
Why: the first real result — the app talks to Cults and sees Foxeek's models.
Who: Claude writes the `CreationDto` record(s) from the P1-02 query and the client bean (URL + Basic auth from config). Foxeek writes `CultsClient.fetchMyCreations()` and a temporary `CommandLineRunner` that logs the result. (In the end Foxeek also wrote `CreationDto` and `MoneyDto` himself.)
Acceptance criteria:
- [x] `fetchMyCreations()` returns `List<CreationDto>` (first page is enough; paging comes in P1-07)
- [x] On start, the log shows "Found N creations" and the names. N matches the Cults dashboard (5 = 5, Foxeek checked)
- [x] The log has no key and no `Authorization` header (0 hits for both, also 0 key hits in `src`)
- [x] Foxeek explains why `List<CreationDto>.class` does not compile, and what the code uses instead ("after compilation the type is erased"; Claude corrected "value" → "type")
- [x] `.\mvnw.cmd test` passes (the context test mocks `CultsClient` with `@MockitoBean`, so tests never call the real API)
Java practice: type erasure — generic types are gone at runtime, so the client needs a type hint (`toEntityList(CreationDto.class)` or `ParameterizedTypeReference<List<CreationDto>>`).
Size: S (≤30 min)

### P1-06 Fetch my sales and log them
Status: Done (2026-12-13)
Why: sales are the money; after this task the app sees every sale and the real net income.
Who: Claude writes `dto/SaleDto` and the small nested record(s) it needs, from the `MySales` query in `docs/cults-queries.graphql`. (Like in P1-05, Foxeek may write the DTOs himself; Claude then reviews them.) Foxeek writes `CultsClient.fetchMySales()` and extends the temporary `CreationsLogRunner` to log the sales. (In the end Foxeek wrote `SaleDto`, `SaleCreationDto`, `fetchMySales()` and a separate temporary `SalesLogRunner`; it is removed in P1-20 together with `CreationsLogRunner`.)
Acceptance criteria:
- [x] `SaleDto` record component names match the JSON keys letter for letter: `id` (String, opaque Base64 id; on `Sale` it is `id`, not `identifier`), `createdAt` (`OffsetDateTime`, keeps the `+01:00` offset), `creation` (nullable), `income` (`MoneyDto`, net, D11), `totalTaxed` (`MoneyDto`, gross)
- [x] `creation` is a small nested record with only `identifier` (not `CreationDto`: it would get `viewsCount` 0 and a null name) (`SaleCreationDto`)
- [x] The query in `CultsClient` is the `MySales` query from `docs/cults-queries.graphql`: no `buyer`, no `user` field
- [x] `fetchMySales()` returns `List<SaleDto>` (first page is enough; paging comes in P1-07)
- [x] On start, the log shows "Found N sales" with N ≥ 27 (baseline), and N matches the Cults dashboard (27 = 27, Foxeek checked)
- [x] On start, the log shows the total net income in euros with 2 decimals (e.g. "Total net income: 52.33 EUR"); ≥ 52.33 EUR (baseline) and matches the Cults dashboard (52.33 EUR)
- [x] The total is summed in cents (whole numbers) and turned into a `BigDecimal` once for the log line (e.g. `BigDecimal.valueOf(cents, 2)`). No `double`/`float` anywhere, and the `Money.value` (Float) field is not used (`long` sum + `BigDecimal.valueOf(total, 2)`; 0 `double`/`float` in `src`)
- [x] All sales have currency EUR (the query default); the code does not add different currencies together (27 of 27 EUR)
- [x] A sale with `creation = null` does not crash the runner (the runner never reads `creation`; the record field may be null)
- [x] The log has no buyer names or emails, no key and no `Authorization` header (0 hits)
- [x] `.\mvnw.cmd test` passes: the context test still uses `@MockitoBean CultsClient`, so it never calls the real API (test log shows "Found 0 sales" and a total of 0.00 EUR)
- [x] Foxeek explains in chat why `double` is wrong for money, using `0.1 + 0.2` ("0.30000000000000004, because double can't store 0.1 exactly"; also: `BigDecimal.valueOf(5010, 2)` → `50.10`)
Java practice: `BigDecimal` for money — `double` is binary, so 0.1 has no exact value and `0.1 + 0.2` gives `0.30000000000000004`. Cents as whole numbers or `BigDecimal` are exact. Also: `OffsetDateTime` vs `LocalDateTime`.
Size: S (≤30 min)

### P1-07 Paging: fetch all pages of creations and sales
Status: Done (2026-12-14)
Why: Cults returns at most 100 items per request; without paging, sale number 101 would silently go missing.
Who: Foxeek writes the paging loop in `CultsClient`. Claude adds a DTO for `total` + `results` only if Foxeek needs one. (No DTO needed: Foxeek used `executeSync()` and read `total` and `results` with `response.field(...)`.)
Acceptance criteria:
- [x] Both queries take `$limit` and `$offset` as GraphQL variables (passed with `.variable(...)`), not hard-coded numbers in the query text (`query MySales($limit: Int, $offset: Int)`, same for `MyCreations`)
- [x] Page size is one constant (e.g. `PAGE_SIZE = 100`; the schema allows 1–100)
- [x] `fetchMyCreations()` and `fetchMySales()` keep asking for the next page until they have `total` items (`do-while`, `offset += PAGE_SIZE`, `while (offset < total)`)
- [x] The loop also stops when a page comes back empty (no endless loop if `total` changes during a sync)
- [x] Proof: with page size 2 for one run, the log still shows "Found 5 creations" and the same sales count as in P1-06; the log shows several requests (one log line per page). Then the page size goes back to 100 (runs with page size 5 and 1: 5 creations, 27 sales, 52.33 EUR; back to 100: 1 request each, same numbers. A run with `offset++` and page size 2 showed 53 sales / 101.95 EUR: the duplicate bug this check is for)
- [x] Each page is added to the result list by a small private helper method that gets the list as a parameter (`addSalePage`, `addCreationPage`)
- [x] Foxeek tries `list = new ArrayList<>()` inside that helper once, sees that the caller's list does not change, then reverts it. He explains in chat why `add` changes the caller's list but `list = new ...` does not (closed by the warm-up instead: he predicted `[A]` for `add("A"); list = new ArrayList<>(); add("B")` — "the method gets a copy of the reference". The hands-on try was skipped)
- [x] `.\mvnw.cmd test` passes
- [x] If over 30 min: finish sales first (5 creations fit in one page for a long time), and split creations paging into its own task (not needed: both done, over 2 evenings)
Java practice: pass-by-value — Java always passes a copy. For an object, it is a copy of the reference: both point to the same list, so `add` is visible to the caller; a new object assigned to the parameter is not.
Size: S (≤30 min)

### P1-08 Docker Desktop on the PC
Status: Done (2026-12-14)
Why: Postgres for development (P1-09) runs in Docker, and later the same `compose.yaml` idea runs on the server.
Who: Foxeek installs; Claude guides step by step. (Docker Desktop was already installed; Foxeek only started it.)
Acceptance criteria:
- [x] Virtualization is on (Task Manager → Performance → CPU → "Virtualization: Enabled"; if not, turn on VT-x in the BIOS) (hypervisor present: WSL2 runs)
- [x] `wsl --status` shows default version 2 (a reboot is normal here)
- [x] Docker Desktop installed with the WSL2 backend, and it starts
- [x] `docker version` shows both Client and Server (29.3.0 / 29.3.0, linux/amd64)
- [x] `docker run --rm hello-world` prints "Hello from Docker!"
- [x] `docker compose version` works (v5.1.0)
- [x] Time box: at 30 min, stop, write in PROGRESS which steps are done, and the team-lead splits the rest into a new task (not needed: about 5 min)
- [x] Fallback: if Docker cannot run on the PC, Status → Blocked, and the team-lead changes P1-09 to run Postgres on the home server (Docker is already there) and connect from the PC over Tailscale (not needed)
Java practice: none (setup). New words: *image* = a packed program with everything it needs; *container* = a running image; *WSL2* = a real Linux kernel inside Windows that Docker uses.
Size: S (≤30 min)

### P1-09 Postgres for development
Status: Done (2026-12-14)
Why: the next tasks (P1-10 … P1-14) store creations and sales, so we need a database.
Who: Claude writes `compose.yaml`, the Maven dependencies, the datasource config and `.env.example` (allowed by CLAUDE.md). Foxeek runs it and answers the check question.
Acceptance criteria:
- [x] `compose.yaml` has only one service, `postgres`: official image with a pinned major version, data in a named volume, port bound to `127.0.0.1` only (not open to the network) (`postgres:18` = 18.7, volume `pgdata` at `/var/lib/postgresql` (the 18+ layout), healthcheck with `pg_isready`)
- [x] AVX rule checked for the image (it also runs on the server in P1-22/P1-23); result written in the PROGRESS entry
- [x] DB name, user and password come from `.env`; `.env.example` lists the new variable names with empty values. No password in any committed file (random password written straight into `.env`, never shown)
- [x] `pom.xml` gets `spring-boot-starter-data-jpa` and the PostgreSQL JDBC driver (runtime scope)
- [x] `application.yml` gets `spring.datasource.url`, `username`, `password` from `.env`. No tables yet (entities come in P1-10) (host and port default to `localhost:5432`, `DB_HOST` can change them for P1-22; `spring.jpa.open-in-view: false`)
- [x] `docker compose up -d` starts Postgres; `docker compose ps` shows it healthy or running (Foxeek: `Up (healthy)`)
- [x] `.\mvnw.cmd spring-boot:run` starts with no errors; the log shows the connection pool started (`HikariPool-1 - Start completed`) (`Database version: 18.7`; still 5 creations / 27 sales; 0 password and 0 key hits in the log)
- [x] `.\mvnw.cmd test` passes. With JPA, the context test needs a database: Claude picks the simplest way for now, and writes it with its trade-off as D14 in `docs/DECISIONS.md` (it matters again in P1-22, where the Docker build may run the tests) (D14: H2 in memory via `@ActiveProfiles("test")`; passes with Postgres stopped)
- [x] Foxeek runs the app with `--debug`, finds `DataSourceAutoConfiguration` under "Positive matches", and explains in chat why Spring made a `DataSource` bean (the object that gives database connections) when nobody wrote one ("the driver is on the classpath and there are datasource properties")
Java practice: Spring Boot auto-configuration — a class on the classpath (the driver, JPA) + `spring.datasource.*` properties → Spring creates the `DataSource` bean by itself (`@ConditionalOnClass`).
Size: S (≤30 min)

### P1-10 Entity `Creation` + repository; Hibernate creates the table (D16)
Status: Done (2026-12-14)
Why: the first step of "store them in PostgreSQL": a table for Foxeek's models, which the sync in P1-11 fills.
Who: Claude sets `spring.jpa.hibernate.ddl-auto: update` in `application.yml`, writes D16 in `docs/DECISIONS.md`, and writes `repository/CreationRepository`. Foxeek writes `entity/Creation` (Claude gives a skeleton with TODOs only if he asks). (In the end Foxeek also wrote `ddl-auto` and `CreationRepository` himself, for practice; Claude wrote D16.)
Acceptance criteria:
- [x] D16 in `docs/DECISIONS.md`: tables come from the entities with `ddl-auto: update` for now; Flyway migrations come in P1-21, before the first deploy. Trade-off: `update` adds new tables and columns, but never drops or changes a column and keeps no history of changes, so it is not safe for the server's real data. The H2 test database (D14) gets its tables the same way
- [x] `Creation` is a class (not a record) in package `entity`, with `@Entity`
- [x] Fields: `id` (`Long`, `@Id` + `@GeneratedValue(strategy = GenerationType.IDENTITY)`, our own database key), `cultsId` (`String`, unique and not null: the Cults `identifier`, opaque, D11), `name`, `slug`, `viewsCount` (`int`), `priceCents` (`int`, whole cents, D11), `currency` (`String`, e.g. `EUR`)
- [x] A `protected` no-args constructor (for Hibernate), one public constructor with all fields except `id`, and getters. No setter for `id`
- [x] No `double`/`float`. No import from the `dto` package: the entity does not know about DTOs (the mapping goes into the sync service in P1-11)
- [x] `CreationRepository extends JpaRepository<Creation, Long>` with `Optional<Creation> findByCultsId(String cultsId)` (Foxeek wrote it)
- [x] With Postgres up, `.\mvnw.cmd spring-boot:run` starts with no errors (still 5 creations / 27 sales in the log; needed one `mvnw clean` first: a stale `SalesLogRunner.class` from before the move to `logging` gave `ConflictingBeanDefinitionException`)
- [x] Proof: `docker compose exec postgres psql -U <POSTGRES_USER> -d <POSTGRES_DB> -c "\d creation"` (names from `.env`; they are not secret, the password is) shows the columns `id`, `cults_id`, `name`, `slug`, `views_count`, `price_cents`, `currency` and a unique constraint on `cults_id` (all 7 columns, `cults_id` not null + UNIQUE CONSTRAINT)
- [x] `.\mvnw.cmd test` passes (H2 creates the same table from the entity)
- [x] Foxeek explains in chat (1) why JPA needs a no-args constructor (e.g. "Hibernate first creates an empty object, then fills its fields from the row") and (2) why an entity is not a record (e.g. "record fields are final and a record has no no-args constructor; an entity must change later, like `viewsCount` in P1-11") (warm-up: "record fields are final and it has no no-args constructor")
Java practice: JPA entity basics — `@Entity`, `@Id`, `@Column(unique = true, nullable = false)`, why a no-args constructor; entity (a row in a table) ≠ DTO (the shape of the API answer).
Size: S (≤30 min)

### P1-11 Sync creations into the database (insert new, update existing)
Status: Done (2026-12-20)
Why: the first real data in the database; after this task the app keeps Foxeek's models and their current views.
Who: Foxeek writes `service/SyncService.syncCreations()` and changes the temporary `CreationsLogRunner` to call it. Claude reviews; no new Claude code. (Foxeek also added `Creation.updateFrom(...)`, a compact constructor in `CreationDto` for a null price, and a `dto/SyncResult(created, updated)` record as the method's return value; in P1-13 it became `SyncResult(created, existing)`, so it fits the sales sync too. After review: the loop body moved to `private boolean syncCreation(dto)`; the log line moved from the runner into `SyncService`; the changeable fields became a parameter object `entity/CreationDetails` (record): the service maps DTO → details once; `new Creation(cultsId, details)` and `updateFrom(details)` both call one private `apply(details)`.)
Acceptance criteria:
- [x] `SyncService` is a `@Service` and gets `CultsClient` and `CreationRepository` by constructor injection
- [x] `syncCreations()` gets all creations with `fetchMyCreations()`, and for each one calls `findByCultsId(dto.identifier())`: found → update it; not found → new `Creation`. Both are saved with `creationRepository.save(...)`
- [x] The update goes through one method on the entity (e.g. `updateFrom(name, slug, viewsCount, priceCents, currency)`), not a setter for every field (`updateFrom(CreationDetails)`)
- [x] The DTO → entity mapping lives in the service; the entity still has no import from `dto`
- [x] No `Optional.get()` and no `isPresent()` + `get()` pair: use `orElseGet`, `map` or `ifPresentOrElse`
- [x] A free model (`price` is null; the schema allows it) does not crash the sync: store `0` cents and `EUR` (the query asks for EUR) (done once at the API edge: compact constructor in `CreationDto` sets `new MoneyDto(0, "EUR")`)
- [x] One log line per sync: "Creations synced: N new, M updated" (logged by `SyncService` itself, so it stays when the runner is removed in P1-20; `syncCreations()` still returns `SyncResult` for the P1-14 test)
- [x] Proof run 1 (empty table): "5 new, 0 updated"; `select count(*) from creation` = 5 (SQL log: 5 × `insert`)
- [x] Proof run 2: "0 new, 5 updated"; the count is still 5 (no duplicates)
- [x] Proof of update: in psql set `views_count = 0` for one row, run the app again, and the row has its real views back (id 3: 0 → 3201; before `updateFrom` it stayed 0, because `save` writes the entity's old values)
- [x] `CreationsLogRunner` calls `syncService.syncCreations()` (temporary; removed in P1-20)
- [x] `.\mvnw.cmd test` passes (the mocked `CultsClient` returns an empty list → "0 new, 0 updated")
- [x] Foxeek explains in chat the difference between `orElse(new Creation(...))` and `orElseGet(() -> new Creation(...))` (e.g. "`orElse` always builds the object, even when the Optional has a value; `orElseGet` builds it only when the Optional is empty") (warm-up: `createDefault()` prints once, "orElse always calls it")
- [x] If over 30 min: stop after run 1 (insert only works), and the update path becomes its own task (not needed: all done in one evening, about 1.5 h)
Java practice: `Optional` — a box that may be empty; `orElse` (value is always computed) vs `orElseGet` (lazy, only when empty); why `get()` without a check is a hidden `NullPointerException`.
Size: S (≤30 min)

### P1-12 Entity `Sale` + repository
Status: Done (2026-12-20)
Why: the second table; sales are the money the dashboard shows.
Who: Foxeek writes `entity/Sale` and `repository/SaleRepository` (he wants the Spring practice, like in P1-10). Claude writes D17 in `docs/DECISIONS.md`.
Acceptance criteria:
- [x] `Sale` is a class (not a record) in package `entity`, with `@Entity`, like `Creation`
- [x] Fields: `id` (`Long`, generated), `cultsSaleId` (`String`, unique and not null: the Cults `Sale.id`), `createdAt` (`Instant`), `cultsCreationId` (`String`, nullable: a sale may have no creation), `incomeCents` (`int`, net, D11), `totalTaxedCents` (`int`, gross), `currency` (`String`)
- [x] A `protected` no-args constructor, one public constructor with all fields except `id`, getters, no setters (a sale never changes after it happens) (getters follow the field names: `getCultsCreationId`; `getId()` returns `Long`, because unboxing a `null` id throws `NullPointerException`)
- [x] No `double`/`float`, no import from `dto` (first version had `MoneyDto`/`SaleCreationDto` fields; changed to flat fields)
- [x] `SaleRepository extends JpaRepository<Sale, Long>` with `@Query("select s.cultsSaleId from Sale s") List<String> findAllCultsSaleIds()` (Foxeek; Claude gives the `@Query` hint: a JPQL query uses entity and field names, not table and column names; used in P1-13) (returns `List<String>`, not `Optional<List<String>>`: an empty list already means "none")
- [x] D17 in `docs/DECISIONS.md` (Claude, 2–4 lines): `createdAt` is an `Instant`, and the link to the creation is the String `cultsCreationId`, not a `@ManyToOne`. Why: see the note below
- [x] Proof: `\d sale` in psql shows `created_at` as `timestamp(6) with time zone`, a unique constraint on `cults_sale_id`, and `cults_creation_id` without "not null" (all three true; `income_cents` and `total_taxed_cents` got NOT NULL by themselves, because they are primitive `int`)
- [x] The app starts with no errors; `.\mvnw.cmd test` passes (started in 4.1 s, 27 sales / 52.33 EUR, 0 key hits)
- [x] Foxeek explains in chat why `Instant` and not `OffsetDateTime` here (e.g. "Postgres stores the moment in UTC and forgets the `+01:00` offset, so an `OffsetDateTime` comes back with another offset. `Instant` is just the moment; we pick the time zone once, when we group by month in P1-16") (Foxeek: "with `Instant` we get back the value we parsed, not an unknown offset"; Claude added: the moment is the same in both, only the offset changes)
Note (team-lead choices, for D17): `Instant` because Postgres `timestamptz` keeps the moment, not the offset; `Instant` says exactly that, and the code that needs a calendar month must choose the zone on purpose. String `cultsCreationId` because it is the simplest for a 30-min task: no relation mapping, no lazy loading, no rule that creations must be saved first, and a sale with `creation = null` or for a deleted model still saves. Stats can join by id in Java. A `@ManyToOne` is in the Parking lot.
Java practice: time types — `Instant` (a moment on the UTC time line) vs `OffsetDateTime` (moment + offset) vs `LocalDateTime` (no zone at all: not a moment).
Size: S (≤30 min)

### P1-13 Sync sales without duplicates (skip known Cults sale ids)
Status: Done (2026-12-20)
Why: the sync runs every day (P1-20); each sale must be in the table exactly once, or the revenue is wrong.
Who: Foxeek writes `SyncService.syncSales()` and changes the temporary `SalesLogRunner` to call it.
Acceptance criteria:
- [x] `syncSales()` gets all sales with `fetchMySales()`
- [x] The known ids are loaded once with `findAllCultsSaleIds()` into a `Set<String>` (`HashSet`). No database query per sale inside the loop (no `existsBy...` in the loop)
- [x] For each sale: id in the set → skip; not in the set → map it to a new `Sale`, save it, and add its id to the set (so the same sale twice in one fetch is saved once; hint: `Set.add` returns `false` when the value is already there)
- [x] Mapping: `createdAt` → `dto.createdAt().toInstant()`; `creation = null` → `cultsCreationId = null` (no crash); `income.cents` → `incomeCents`; `totalTaxed.cents` → `totalTaxedCents`; `currency` from `income`
- [x] Known sales are never updated (a sale does not change)
- [x] One log line per sync: "Sales synced: N new, M skipped"
- [x] Proof run 1 (empty table): "27 new, 0 skipped"; `select count(*) from sale` = 27; `select sum(income_cents) from sale` = 5233 (= 52.33 EUR, P1-06) (all three true; all 27 `cults_creation_id` values match a `creation.cults_id`)
- [x] Proof run 2: "0 new, 27 skipped"; the count is still 27
- [x] `SalesLogRunner` calls `syncService.syncSales()` (temporary; removed in P1-20)
- [x] `.\mvnw.cmd test` passes
- [x] Foxeek explains in chat (1) why a `Set` and not a `List` for `contains` (e.g. "`HashSet` jumps to the right bucket by `hashCode`; a `List` checks every element") and (2) why this works with `String` but would not work with a `Set<Sale>` (e.g. "`String` overrides `equals` and `hashCode` by content; `Sale` has neither, so two objects for the same sale count as different") (Foxeek: (1) "`HashSet` finds by `hashCode`, a `List` checks all elements"; (2) `contains` gives `false`, "because `Object` compares references, not `cultsSaleId`". Claude added: inside the bucket `HashSet` still calls `equals`, so both methods matter)
Java practice: `Set` vs `List` for `contains`; the `equals`/`hashCode` contract (equal objects must have the same hash code).
Size: S (≤30 min)

### P1-14 Mockito test for `SyncService` (new, updated, duplicate)
Status: Done (2026-12-24)
Why: the sync logic decides what lands in the database; a fast unit test catches a duplicate or a lost update before the dashboard shows wrong numbers.
Who: Foxeek writes `src/test/java/.../service/SyncServiceTest`. Claude reviews.
Acceptance criteria:
- [x] No Spring context: `@ExtendWith(MockitoExtension.class)`, `@Mock` for `CultsClient`, `CreationRepository` and `SaleRepository`, and `@InjectMocks SyncService` (or `new SyncService(...)` in the test)
- [x] Test 1 "new creation is saved": the client returns 1 creation, `findByCultsId` returns `Optional.empty()`. An `ArgumentCaptor<Creation>` catches the object passed to `save`; the test checks `cultsId`, `name`, `viewsCount` and `priceCents`
- [x] Test 2 "existing creation is updated, not duplicated": `findByCultsId` returns an existing `Creation` with old views. After the sync, `save` was called exactly once (`verify(..., times(1))`) with the same object (`assertSame`), and it has the new `viewsCount`
- [x] Test 3 "known sale is skipped": `findAllCultsSaleIds` returns the sale's id, the client returns that sale, and `verify(saleRepository, never()).save(any())`
- [x] Each test has given / when / then parts (comments are fine) and a name that says the behaviour
- [x] Each test fails when the code is wrong: Foxeek removes the "skip known id" check once, sees test 3 go red, and puts it back
- [x] `.\mvnw.cmd test` passes; the new tests need no network and no database
- [x] Foxeek explains in chat what `when`, `verify` and `ArgumentCaptor` do (e.g. "`when` tells the mock what to return; `verify` checks that a call happened; `ArgumentCaptor` catches the object the service passed, so I can check its fields") (Foxeek, with a basket: `when` = "we say there are 3 apples in the basket"; `verify` = "we check that somebody took the apples out"; `ArgumentCaptor` = "a person who shows you what was in the basket". Claude added: the captor holds the same object, not a copy, so `assertSame` works)
- [x] If Mockito reports `UnnecessaryStubbingException`: a `when(...)` is not used by that test; remove it (strict stubs) (not needed: not reported)
- [x] If over 30 min: keep tests 1 and 2, and test 3 becomes its own task (not needed: all 3 tests are written)
Java practice: Mockito — `when(...).thenReturn(...)`, `verify(...)`, `never()`, `ArgumentCaptor`; a unit test with mocks vs the Spring context test.
Size: S (≤30 min)

### P1-14b Test `newSaleIsSaved`
Status: Done (2026-12-24)
Why: found in the P1-14 review: no test covered saving a new sale, or a sale with no creation.
Who: Foxeek.
Acceptance criteria:
- [x] `findAllCultsSaleIds()` returns an empty list; the captor catches the saved `Sale`
- [x] All 6 fields are checked; `creation = null` gives `cultsCreationId = null`; `10:00+01:00` is saved as `09:00Z`
- [x] The test turns red when the service is broken: no `save`, no null check, income and totalTaxed swapped, wrong currency, offset ignored
- [x] `.\mvnw.cmd test` passes (5 tests)
Java practice: Mockito, `OffsetDateTime` → `Instant`.
Size: S (about 10 min)

### P1-15 Stats: conversion % + JUnit tests
Status: Done (2026-12-24)
Why: conversion (sales ÷ views) shows which models sell well for the attention they get; it is the first number of the dashboard logic.
Who: Foxeek writes `service/StatsCalculator` and `src/test/java/.../service/StatsCalculatorTest`. Claude reviews and gives hints, not code.
Acceptance criteria:
- [x] `StatsCalculator` is a plain class in package `service`: no repository, no `CultsClient`, no Spring annotation yet (P1-18 connects it to Spring)
- [x] One method `conversionPercent(int salesCount, int viewsCount)` returns a `BigDecimal` in percent, always with 2 decimals, rounded `HALF_UP`. No `double`/`float`
- [x] Edge case 0 views: `0` sales / `0` views → `0.00`, and `1` sale / `0` views → `0.00` (no `ArithmeticException`)
- [x] Edge case 0 sales: `0` / `100` → `0.00`
- [x] Integer division trap: `1` / `200` → `0.50`. The result `0.00` means `int` was divided by `int`; the result `1.00` means the code rounded too early, before the step to percent
- [x] Rounding: `1` / `3` → `33.33`, `2` / `3` → `66.67` (a division that never ends must not throw), and exactly half: `1` / `800` = 0.125 → `0.13`
- [x] More sales than views: `3` / `2` → `150.00`. Do not cut it to 100: a strange number on the dashboard is a signal to check the data
- [x] Each case above is a JUnit 5 test with a name that says the behaviour (one `@ParameterizedTest` for the rounding cases is allowed, not required). Expected values are written by hand, not calculated in the test (one `@ParameterizedTest` with 7 `@CsvSource` rows + `zeroViewsGivesZero`)
- [x] The test has no `@SpringBootTest`, no Mockito and no database: it creates the object with `new`
- [x] Foxeek removes the check for 0 views once, sees the test go red, and puts it back (2 runs red: `1`/`0` and `0`/`0`)
- [x] `.\mvnw.cmd test` passes (the 5 old tests too) (13 tests)
- [x] Foxeek explains in chat (1) what `1 / 200` gives in Java and why, and (2) why `assertEquals` says that the `BigDecimal` values `0.5` and `0.50` are different (first answer to (1) was "a double"; after a hint he explained why `double z = 1 / 200` and `1.0 / 200` differ: in `z` both operands are `int`. (2) "a different number of digits after the point"; Claude added the term scale)
- [x] If over 30 min: keep 0 views, `1` / `200` and `2` / `3`; the other cases become their own task (not needed: all cases are covered)
Open question (does not block this task, the method only gets two numbers; needed in P1-16b): what counts as a sale? Recommendation: every row in `sale` whose `cultsCreationId` equals the model's `cultsId`, also with income 0. Both numbers are then "all time": all sales ÷ total views.
Java practice: JUnit 5 basics and edge cases; `int` division cuts off the decimals; `BigDecimal` division needs a scale and a rounding mode.
Size: S (≤30 min)

### P1-16 Stats: revenue per month for a list of sales + tests
Status: Ready
Why: revenue per month shows if the business grows; the roadmap asks for it per model, and this method works for any list of sales.
Who: Foxeek writes the method in `StatsCalculator` and its tests. Claude reviews and gives hints, not code.
Acceptance criteria:
- [ ] `revenuePerMonth(List<Sale> sales)` returns a `Map<YearMonth, Long>`: month → sum of `incomeCents` (net, D11), in whole cents. No `double`/`float`
- [ ] It is written with a stream and `Collectors.groupingBy` (hint: there is a version with 3 arguments; one of them chooses the kind of map)
- [ ] The months come out in order, oldest first
- [ ] The time zone is one named constant in `StatsCalculator`. The code never uses `ZoneId.systemDefault()`: the PC and the server can have different zones
- [ ] Test "sales of one month are added": two sales in November (250 and 300 cents) and one in December → 2 entries, November = 550. `totalTaxedCents` has other values than `incomeCents`, so a mix-up turns the test red
- [ ] Test "month border in winter": a sale at `2026-11-30T23:30:00Z` belongs to `2026-12`
- [ ] Test "month border in summer": a sale at `2026-06-30T22:30:00Z` belongs to `2026-07` (this fails with a fixed `+01:00` offset: summer time is `+02:00`)
- [ ] Test "empty list" → empty map, not `null`
- [ ] A month with no sales is not in the map (the page decides later if it shows a 0)
- [ ] Foxeek uses one `Stream` variable twice once, reads the exception, and reverts it. He explains in chat why the second use fails and why calling `sales.stream()` again is fine
- [ ] `.\mvnw.cmd test` passes; the tests need no Spring and no database
- [ ] If over 30 min: keep the method, the "added" test and the winter border test; the rest becomes its own task
Open question (answer before you write the constant): which time zone? Recommendation: `Europe/Paris`. Cults is a French site, so its dashboard probably uses it, and Poland has the same clock time all year. This is an assumption; P1-24 checks it against the Cults dashboard.
Java practice: streams — `groupingBy` with a second collector for the sum; a stream can be used only once; `Instant` + time zone → `YearMonth`.
Size: S (≤30 min)

### P1-16b Stats: one row per model (join sales to creations) + tests
Status: Ready
Why: the dashboard shows one row per model; this step puts views, sales, revenue and conversion together. Split from P1-17, because join + sorting does not fit in 30 min.
Who: Foxeek writes the record `dto/ModelStats` (next to `SyncResult`), the method in `StatsCalculator`, and the tests. Claude reviews and gives hints, not code.
Acceptance criteria:
- [ ] `ModelStats` is a record: `cultsId`, `name`, `viewsCount` (`int`), `salesCount` (`int`), `revenueCents` (`long`, net), `conversionPercent` (`BigDecimal`), `revenuePerMonth` (`Map<YearMonth, Long>`)
- [ ] `modelStats(List<Creation> creations, List<Sale> sales)` returns a `List<ModelStats>`: exactly one row per creation. No sorting yet (P1-17)
- [ ] The join is `Sale.cultsCreationId` = `Creation.cultsId` (D17). The sales are grouped by model once, before the rows are built
- [ ] It calls `conversionPercent` and `revenuePerMonth`; their logic is not copied
- [ ] Test "two models": each model gets only its own sales (check `salesCount`, `revenueCents` and `conversionPercent` with different numbers for each model)
- [ ] Test "model with no sales": it still has a row with 0 sales, 0 cents, `0.00` % and an empty map (trap: a lookup in a `Map` gives `null` for a missing key)
- [ ] Test "sale without a model": one sale with `cultsCreationId = null` and one with an unknown id do not crash the method and are in no row (trap: `groupingBy` does not accept a `null` key)
- [ ] `.\mvnw.cmd test` passes; the tests need no Spring and no database (`new Creation(...)` and `new Sale(...)` are enough, no mocks)
- [ ] Foxeek explains in chat what `Map.get` returns for a missing key and which `Map` method avoids the `null` check
- [ ] If over 30 min: keep the method, "two models" and "model with no sales"; the "sale without a model" part becomes its own task
Open question: should sales without a model be visible somewhere? Recommendation: not now. All 27 sales matched a model on 2026-12-20, so nothing is lost today. If P1-24 finds a difference, add one "Other" row then.
Java practice: `Map` as a lookup table — `get` vs `getOrDefault`, `null` keys; a record as a result type.
Size: S (≤30 min)

### P1-17 Stats: top models first (by revenue, then sales) + test
Status: Ready
Why: the best models must be at the top of the dashboard, so Foxeek sees at once what to make more of.
Who: Foxeek writes the method in `StatsCalculator` and the tests. Claude reviews and gives hints, not code.
Acceptance criteria:
- [ ] `topModelsFirst(List<ModelStats> stats)` returns a new sorted list: `revenueCents` from high to low; same revenue → `salesCount` from high to low; still the same → `name` A–Z (so models with 0 sales do not change places after every sync)
- [ ] The order is built with `Comparator.comparing...` and `thenComparing...`, not with a hand-written `compare` that subtracts numbers
- [ ] The list that comes in is not changed. The test passes a `List.of(...)`, which throws an exception if the method tries to sort it in place
- [ ] Test "revenue first": a model with fewer sales but more revenue is above a model with more sales
- [ ] Test "same revenue": the model with more sales is first
- [ ] Test "same revenue and sales": A–Z by name
- [ ] In every test the input is NOT already in the right order (otherwise a method that does nothing passes)
- [ ] Foxeek moves `reversed()` to the end of the chain once, sees which test goes red, and puts it back
- [ ] `.\mvnw.cmd test` passes; the tests need no Spring and no database
- [ ] Foxeek explains in chat (1) what `reversed()` turns around: only the last rule or everything before it, and (2) pass-by-value: if the method sorted the given list in place, would the caller see it, and why
Java practice: `Comparator` chains — `reversed()` and `thenComparing`; pass-by-value again (a copy of the reference, the same list).
Size: S (≤30 min)

### Next (not Ready yet, in this order)

A task moves to Ready only when there are fewer than 5 Ready tasks. Each one gets full acceptance criteria then.

1. **P1-18 REST endpoint `GET /api/stats` + `@WebMvcTest`** — Claude: response DTO. Foxeek: controller + test. Practice: layers controller → service → repository; `@MockitoBean`.
2. **P1-19 Dashboard page (one table, readable on a phone)** — Claude: Thymeleaf HTML/CSS. Foxeek: the `@Controller` method. Practice: `@Controller` + `Model` vs `@RestController`.
3. **P1-20 Daily sync with `@Scheduled` (once at start + daily at 06:00); remove the temporary `CreationsLogRunner` and `SalesLogRunner`** — Foxeek. Practice: `@EnableScheduling`, cron, time zone.
4. **P1-21 Flyway migrations instead of `ddl-auto: update` (D16)** — Claude: Flyway dependency and config; check first that the Flyway version supports Postgres 18 and runs on H2 for the tests. Foxeek: `V1__create_creation_and_sale.sql` from the current tables (`\d creation`, `\d sale` as a guide), then `ddl-auto: validate`. The dev database can simply be dropped and synced again (all data comes from Cults). Practice: SQL `CREATE TABLE`, `UNIQUE`; why schema changes need versions.
5. **P1-22 Dockerfile + `compose.yaml` with app + Postgres, small memory (e.g. `-Xmx256m`)** — Claude. Check the AVX rule for every image (`eclipse-temurin:21-jre`, `postgres`). No Java practice (Docker).
6. **P1-23 Deploy on the home server** — Foxeek runs, Claude guides: first rename or delete the old `~/print-pipeline` folder (same name as the new clone), then `git clone`, copy `.env`, `docker compose up -d`, open from the phone over Tailscale. No Java practice (ops).
7. **P1-24 Check the numbers against the Cults dashboard (3 models, 2 months: views, sales, revenue); fix differences (time zone, gross vs net)** — Foxeek + team-lead. This is the Phase 1 "Done when" check (like a PQ in pharma validation).

## Parking lot (ideas, not now)

- New home server with an AVX2 CPU (any used Intel 4th gen or newer, e.g. OptiPlex 7020/9020 or a 1L "Micro" PC, roughly 200–400 zł): runs the newest Claude Code and Remote Control, and uses less power. First thing to buy with Cults money.
- Views per month per model (needs a daily snapshot of views). Phase 1 shows total views only.
- "Sync now" button on the dashboard. Phase 1 syncs at start and once a day.
- `@ManyToOne` from `Sale` to `Creation` instead of the String `cultsCreationId` (D17) — only if the stats code really needs it.
- Move tasks from this file to GitHub Issues.
- Printables as a second platform.
- Online payment in the shop (Phase 4 takes orders only, D10).
- Modular Phone Farm system as its own product line (tracked in docs/MODELS.md, standard in D7).
- Pharma validation templates (URS, IQ/OQ/PQ) on Etsy/Gumroad.
- Summary of Foxeek's old EPAM tutor chat as `docs/learning-history.md`, so the java-tutor knows what he already covered.
