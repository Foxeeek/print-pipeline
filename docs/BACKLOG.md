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

### Next (not Ready yet, in this order)

A task moves to Ready only when there are fewer than 5 Ready tasks. Each one gets full acceptance criteria then.

1. **P1-06 Fetch my sales and log them** — Claude: `SaleDto`. Foxeek: `fetchMySales()`. Practice: `BigDecimal` for money (why not `double`).
2. **P1-07 Paging: fetch all pages of creations and sales** — Foxeek. Practice: pass-by-value (a method gets a copy of the list reference: `add` works, `list = new ArrayList<>()` does not).
3. **P1-08 Docker Desktop on the PC** — Foxeek installs, Claude helps. Setup. If WSL2 takes over 30 min, stop and split. Fallback: use a dev database on the server over Tailscale.
4. **P1-09 Postgres for development** — Claude: `compose.yaml` with only `postgres` (official image, fine without AVX) + JPA and driver dependencies + datasource config. Practice: Spring Boot auto-configuration (driver on the classpath → `DataSource` bean).
5. **P1-10 Entities `Creation` and `Sale` + repositories** — Foxeek: entities (Claude gives a TODO skeleton if needed). Claude: repository interfaces. Practice: why a JPA entity needs a no-args constructor and is not a record.
6. **P1-11 Sync creations into the DB (insert new, update existing by Cults id)** — Foxeek: `SyncService`. Practice: `Optional` (`findByCultsId`, `orElse` vs `orElseGet`).
7. **P1-12 Sync sales without duplicates (skip known Cults sale ids)** — Foxeek. Practice: `Set` vs `List` for `contains`; `equals` and `hashCode`.
8. **P1-13 Mockito test for `SyncService` (new, updated, duplicate)** — Foxeek. Practice: Mockito `when`, `verify`, `ArgumentCaptor`.
9. **P1-14 Stats: conversion % per model + JUnit tests (views = 0 → 0 %, rounding)** — Foxeek. Practice: JUnit 5 basics and edge cases.
10. **P1-15 Stats: revenue per month for a list of sales + tests** — Foxeek. Practice: streams `groupingBy` by `YearMonth`; a stream can be used only once.
11. **P1-16 Stats: top models first (by revenue, then sales) + test** — Foxeek. Practice: `Comparator.comparing(...).reversed().thenComparing(...)`.
12. **P1-17 REST endpoint `GET /api/stats` + `@WebMvcTest`** — Claude: response DTO. Foxeek: controller + test. Practice: layers controller → service → repository; `@MockitoBean`.
13. **P1-18 Dashboard page (one table, readable on a phone)** — Claude: Thymeleaf HTML/CSS. Foxeek: the `@Controller` method. Practice: `@Controller` + `Model` vs `@RestController`.
14. **P1-19 Daily sync with `@Scheduled` (once at start + daily at 06:00); remove the P1-05 runner** — Foxeek. Practice: `@EnableScheduling`, cron, time zone.
15. **P1-20 Dockerfile + `compose.yaml` with app + Postgres, small memory (e.g. `-Xmx256m`)** — Claude. Check the AVX rule for every image (`eclipse-temurin:21-jre`, `postgres`). No Java practice (Docker).
16. **P1-21 Deploy on the home server** — Foxeek runs, Claude guides: first rename or delete the old `~/print-pipeline` folder (same name as the new clone), then `git clone`, copy `.env`, `docker compose up -d`, open from the phone over Tailscale. No Java practice (ops).
17. **P1-22 Check the numbers against the Cults dashboard (3 models, 2 months: views, sales, revenue); fix differences (time zone, gross vs net)** — Foxeek + team-lead. This is the Phase 1 "Done when" check (like a PQ in pharma validation).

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
