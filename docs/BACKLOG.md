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

Plan: 22 tasks (P1-01 … P1-22). At 5 evenings a week that is about 5 weeks. With the holidays, plan for the **end of January 2027**. Claude-only tasks (P1-01, P1-04, P1-20) are fast. Foxeek's tasks will often take longer: if a task goes over 30 min, stop, write down what is done, and split it.
Order: API first (see real data early) → database → stats logic with tests → web page → daily sync → server.
Who writes what (D2): Claude = build files, config, Docker, DTOs, skeletons with TODOs. Foxeek = domain classes, services, business rules, and their tests.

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
Who: Claude writes `dto/SaleDto` and the small nested record(s) it needs, from the `MySales` query in `docs/cults-queries.graphql`. (Like in P1-05, Foxeek may write the DTOs himself; Claude then reviews them.) Foxeek writes `CultsClient.fetchMySales()` and extends the temporary `CreationsLogRunner` to log the sales. (In the end Foxeek wrote `SaleDto`, `SaleCreationDto`, `fetchMySales()` and a separate temporary `SalesLogRunner`; it is removed in P1-19 together with `CreationsLogRunner`.)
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
Why: the next tasks (P1-10 … P1-13) store creations and sales, so we need a database.
Who: Claude writes `compose.yaml`, the Maven dependencies, the datasource config and `.env.example` (allowed by CLAUDE.md). Foxeek runs it and answers the check question.
Acceptance criteria:
- [x] `compose.yaml` has only one service, `postgres`: official image with a pinned major version, data in a named volume, port bound to `127.0.0.1` only (not open to the network) (`postgres:18` = 18.7, volume `pgdata` at `/var/lib/postgresql` (the 18+ layout), healthcheck with `pg_isready`)
- [x] AVX rule checked for the image (it also runs on the server in P1-20); result written in the PROGRESS entry
- [x] DB name, user and password come from `.env`; `.env.example` lists the new variable names with empty values. No password in any committed file (random password written straight into `.env`, never shown)
- [x] `pom.xml` gets `spring-boot-starter-data-jpa` and the PostgreSQL JDBC driver (runtime scope)
- [x] `application.yml` gets `spring.datasource.url`, `username`, `password` from `.env`. No tables yet (entities come in P1-10) (host and port default to `localhost:5432`, `DB_HOST` can change them for P1-20; `spring.jpa.open-in-view: false`)
- [x] `docker compose up -d` starts Postgres; `docker compose ps` shows it healthy or running (Foxeek: `Up (healthy)`)
- [x] `.\mvnw.cmd spring-boot:run` starts with no errors; the log shows the connection pool started (`HikariPool-1 - Start completed`) (`Database version: 18.7`; still 5 creations / 27 sales; 0 password and 0 key hits in the log)
- [x] `.\mvnw.cmd test` passes. With JPA, the context test needs a database: Claude picks the simplest way for now, and writes it with its trade-off as D14 in `docs/DECISIONS.md` (it matters again in P1-20, where the Docker build may run the tests) (D14: H2 in memory via `@ActiveProfiles("test")`; passes with Postgres stopped)
- [x] Foxeek runs the app with `--debug`, finds `DataSourceAutoConfiguration` under "Positive matches", and explains in chat why Spring made a `DataSource` bean (the object that gives database connections) when nobody wrote one ("the driver is on the classpath and there are datasource properties")
Java practice: Spring Boot auto-configuration — a class on the classpath (the driver, JPA) + `spring.datasource.*` properties → Spring creates the `DataSource` bean by itself (`@ConditionalOnClass`).
Size: S (≤30 min)

### Next (not Ready yet, in this order)

A task moves to Ready only when there are fewer than 5 Ready tasks. Each one gets full acceptance criteria then.

1. **P1-10 Entities `Creation` and `Sale` + repositories** — Foxeek: entities (Claude gives a TODO skeleton if needed). Claude: repository interfaces. Practice: why a JPA entity needs a no-args constructor and is not a record.
2. **P1-11 Sync creations into the DB (insert new, update existing by Cults id)** — Foxeek: `SyncService`. Practice: `Optional` (`findByCultsId`, `orElse` vs `orElseGet`).
3. **P1-12 Sync sales without duplicates (skip known Cults sale ids)** — Foxeek. Practice: `Set` vs `List` for `contains`; `equals` and `hashCode`.
4. **P1-13 Mockito test for `SyncService` (new, updated, duplicate)** — Foxeek. Practice: Mockito `when`, `verify`, `ArgumentCaptor`.
5. **P1-14 Stats: conversion % per model + JUnit tests (views = 0 → 0 %, rounding)** — Foxeek. Practice: JUnit 5 basics and edge cases.
6. **P1-15 Stats: revenue per month for a list of sales + tests** — Foxeek. Practice: streams `groupingBy` by `YearMonth`; a stream can be used only once.
7. **P1-16 Stats: top models first (by revenue, then sales) + test** — Foxeek. Practice: `Comparator.comparing(...).reversed().thenComparing(...)`.
8. **P1-17 REST endpoint `GET /api/stats` + `@WebMvcTest`** — Claude: response DTO. Foxeek: controller + test. Practice: layers controller → service → repository; `@MockitoBean`.
9. **P1-18 Dashboard page (one table, readable on a phone)** — Claude: Thymeleaf HTML/CSS. Foxeek: the `@Controller` method. Practice: `@Controller` + `Model` vs `@RestController`.
10. **P1-19 Daily sync with `@Scheduled` (once at start + daily at 06:00); remove the P1-05 runner** — Foxeek. Practice: `@EnableScheduling`, cron, time zone.
11. **P1-20 Dockerfile + `compose.yaml` with app + Postgres, small memory (e.g. `-Xmx256m`)** — Claude. Check the AVX rule for every image (`eclipse-temurin:21-jre`, `postgres`). No Java practice (Docker).
12. **P1-21 Deploy on the home server** — Foxeek runs, Claude guides: first rename or delete the old `~/print-pipeline` folder (same name as the new clone), then `git clone`, copy `.env`, `docker compose up -d`, open from the phone over Tailscale. No Java practice (ops).
13. **P1-22 Check the numbers against the Cults dashboard (3 models, 2 months: views, sales, revenue); fix differences (time zone, gross vs net)** — Foxeek + team-lead. This is the Phase 1 "Done when" check (like a PQ in pharma validation).

## Parking lot (ideas, not now)

- New home server with an AVX2 CPU (any used Intel 4th gen or newer, e.g. OptiPlex 7020/9020 or a 1L "Micro" PC, roughly 200–400 zł): runs the newest Claude Code and Remote Control, and uses less power. First thing to buy with Cults money.
- Views per month per model (needs a daily snapshot of views). Phase 1 shows total views only.
- "Sync now" button on the dashboard. Phase 1 syncs at start and once a day.
- Move tasks from this file to GitHub Issues.
- Printables as a second platform.
- Online payment in the shop (Phase 4 takes orders only, D10).
- Modular Phone Farm system as its own product line (tracked in docs/MODELS.md, standard in D7).
- Pharma validation templates (URS, IQ/OQ/PQ) on Etsy/Gumroad.
- Summary of Foxeek's old EPAM tutor chat as `docs/learning-history.md`, so the java-tutor knows what he already covered.
