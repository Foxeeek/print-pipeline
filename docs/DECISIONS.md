# Decisions

## D1 — Java 21 + Spring Boot + PostgreSQL (2026-12-06)
Why: it is what Foxeek learns at EPAM and what junior Java jobs ask for. Java 21 is already on the server (Debian 13). Maven runs through the wrapper (`mvnw`).

## D2 — Foxeek writes the core logic (2026-12-06)
AI writes boilerplate, configs and skeletons, and reviews code. Core logic and tests are Foxeek's.
Why: the project must teach Java, not only work.

## D3 — Tasks live in docs/BACKLOG.md (2026-12-06)
Why: no extra tools to set up. Move to GitHub Issues later.

## D4 — Everything in English (2026-12-06) — replaced by D13
Chat, code, commits, docs. AI adds "English fixes" to replies.

## D5 — CAD stays in Fusion 360 (Python API) (2026-12-06) — replaced by D15
Java only starts scripts and collects files.
Why: Fusion's API is Python; no reason to fight it.

## D6 — Secrets only in .env (2026-12-06)
`.env` is git-ignored. Never commit or print a key.

## D7 — Modular Phone Farm standard (2026-12-06)
Pitch 15 mm, modules 2/3/5/10, sliding dovetail, M8 rods for floors, 120 mm fan module = 8 pitches.
Why: one system instead of many separate racks; higher price per sale.

## D8 — Work on the PC, run on the server (2026-12-06)
Claude Code (desktop app) on the Windows PC for all work, including CAD. The home server only runs the app and the database and gets code from GitHub.
Why: the server CPU has no AVX, so only Claude Code v2.0.0 runs there and Remote Control is impossible.

## D9 — Agent chats inside our web app (2026-12-06)
Phone access to the agents goes through chat pages in our own app on the server, which call Claude Code headless (`claude -p --model claude-sonnet-5-5`). Fallback: Anthropic API key.
Why: the server is always on; the PC is not. Also a good Java task (processes, JSON, web UI).

## D10 — New phase order; finish each phase first (2026-12-07)
Order: 1 Sales Tracker, 2 Agent Chats, 3 Model Catalog + price calculator, 4 Shop, 5 Marketing Content, 6 Social, 7 Cults Listing Generator, 8 CAD Orchestration. A phase starts only when the one before it is done. No Allegro for now. The Phase 4 shop takes orders only, with no online payment for now.
Why: Foxeek's priority — the shop, marketing and social channels come before the Cults listing generator and CAD automation. One phase at a time keeps the scope small.

## D11 — Revenue = Cults `income`, money in cents (2026-12-08)
Revenue in the Sales Tracker uses `Sale.income` (net: what Foxeek gets after the 20% Cults commission, VAT not included). Money is stored as whole cents (`Money.cents`), never as `Money.value` (Float). Cults ids are opaque Strings.
Why: checked by hand on 2 sales (P1-02): `income` matches the Cults dashboard. Cents and `BigDecimal` have no rounding errors; `double` does.

## D12 — GraphQL client = `HttpSyncGraphQlClient` (2026-12-13)
We use `HttpSyncGraphQlClient` from `spring-graphql`, built on a `RestClient` with HTTP Basic auth (Cults username + API key from `.env`). Under the hood it sends a POST with the query as JSON and gets back JSON with `data` and `errors`.
Why: GraphQL returns errors with HTTP 200, and this client handles `errors` for us (plain `RestClient` would need our own check). Also it maps only one path of the answer (e.g. `myself.creationsBatch`) to records, so we write fewer records. Cost: extra dependencies (`graphql-java`, `reactor-core`).

## D13 — Chat in Ukrainian, code and docs in English (2026-12-13)
Replaces D4. Chat and explanations are in Ukrainian, with technical terms in English plus a short translation. Code, commits, `docs/` and agent files stay in English. "English fixes" only when Foxeek writes in English. He switches the chat back to English when he understands the main Spring principles; he decides when.
Why: in P1-05 Foxeek lost the thread ("I don't understand what or why"). The block was the English explanations, not the Java. Learning to program comes first now; English he learns in parallel. Code and docs stay in English because that is the standard in every company, and the repo is part of his portfolio.

## D14 — Tests use H2 in memory, the app uses Postgres (2026-12-14)
The Spring context test runs with `@ActiveProfiles("test")`; `src/test/resources/application-test.yml` points the datasource to H2 in memory (`MODE=PostgreSQL`, test scope only). The app itself uses Postgres 18 from `compose.yaml`.
Why: the simplest way to keep `mvnw test` working without Docker or a password — on the PC, and later in the Docker build (P1-22).
Trade-off: H2 is not Postgres. It is fine for the context test and simple JPA mappings. When a repository test needs real Postgres behaviour (Postgres-only SQL, types, time zones), switch those tests to Testcontainers (a real Postgres in Docker per test run) and decide how P1-22 runs them.

## D15 — CAD in Sculta instead of Fusion 360 (2026-12-14)
Replaces D5. New models are written as `Sculta-Pipe` scripts in `cad/<model-slug>/model.sculta` and built with the `sculta` CLI (or its MCP server in a Claude Code session): https://github.com/wrong-nebula/sculta. Java still makes no geometry; in Phase 8 it only runs `sculta` and collects the files.
Why: Foxeek's choice. Sculta is a small headless engine made for AI agents: one text script per model (easy to review and keep in git), parameters are plain variables, exports STL, 3MF and STEP, has a lint and a 4-view preview render. It runs on Windows and Linux with ~6–14 MB RAM, so Phase 8 may run on the home server without the PC.
Trade-offs and checks:
- Very new (repo created 2026-12-02, v0.4.x): the language may change. Pin the version we use and write it in each model's README.
- It is a mesh (polyhedral) kernel, not Fusion's B-rep with a feature history. Round holes are polygons: use more segments (`segs=64`) for fit-critical holes and pins, and test fits with a print (joint tester).
- GPL-3.0: fine for us. We use the tool and sell its output files; we do not ship Sculta inside our product.
- AVX rule: test the Linux binary on the home server before Phase 8 depends on it.
- Install it yourself from the official releases; agents do not run remote install scripts.
- No models existed in Fusion yet (`cad/` was empty), so nothing to migrate.

## D16 — Tables from the entities (`ddl-auto: update`) until Flyway (2026-12-14)
For now Hibernate creates the tables from the `@Entity` classes: `spring.jpa.hibernate.ddl-auto: update`, on Postgres and on the H2 test database (D14). In P1-21, before the first deploy, Flyway migrations (versioned SQL files) take over and `ddl-auto` becomes `validate`.
Why: the simplest start. No SQL to write while the entities still change every task, and the dev database can be dropped and synced again at any time (all data comes from Cults).
Trade-off: `update` only adds tables and columns. It never drops or changes a column (a renamed field leaves the old column behind) and keeps no history of changes, so it is not safe for the real data on the server.

## D17 — `Sale.createdAt` is an `Instant`; the link to the model is a String id (2026-12-20)
`Sale.createdAt` is an `Instant`, not an `OffsetDateTime`. `Sale` keeps the Cults model id as a plain `String cultsCreationId` (nullable), not a `@ManyToOne` to `Creation`.
Why `Instant`: Postgres `timestamptz` stores the moment in UTC and drops the offset, so an `OffsetDateTime` would come back with another offset than Cults sent. `Instant` is exactly "a moment". The code that needs a calendar month (P1-16) must choose the time zone on purpose.
Why a String id: no relation mapping and no lazy loading, creations do not have to be saved first, and a sale with no creation or for a deleted model still saves. Stats join sales to creations by id in Java. A `@ManyToOne` waits in the Parking lot.
