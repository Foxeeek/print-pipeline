# Roadmap

Work only on the current phase. A phase is done when every "Done when" item is true.

## Phase 0 — Setup ← CURRENT

- Repo with the AI team files (CLAUDE.md, agents, commands, docs).
- Cults API key in `.env` (not committed).
- JDK 21, Maven and git on the home server (app + database only).
- Repo pushed to a private GitHub repo.

**Done when:** `/start` works in a cloud Claude Code session and `java -version` on the server shows 21.

## Phase 1 — Sales Tracker (MVP)

- Explore the Cults GraphQL schema; save it to `docs/cults-schema.graphql`.
- Spring Boot app that fetches my creations, views and sales from the API.
- Store them in PostgreSQL.
- A REST endpoint and one simple page: per model — views, sales, conversion %, revenue per month.
- Daily sync with `@Scheduled`.
- Tests for the stats logic (conversion, revenue per month).
- Docker Compose (app + Postgres), deployed on the home server.

**Done when:** the app runs on the home server and its numbers match the Cults dashboard.

## Phase 2 — Model Catalog

- Entities: Model, Family, Status (Idea → Designed → Printed → Published).
- CRUD + import of `docs/MODELS.md`.
- Link published models to their Cults stats from Phase 1.

**Done when:** the spreadsheet is no longer needed.

## Phase 3 — Listing Generator

- Generate title, description and tags from catalog data (templates).
- Publish or update listings through the API **only if** the schema has the mutations for it. If not, export text for copy-paste.

**Done when:** a new listing takes under 5 minutes.

## Phase 4 — CAD Orchestration

- From the catalog, start a Fusion script on the PC with the model's parameters and collect the STL/STEP files.

**Done when:** one click (or command) makes all variants of a parametric model.
