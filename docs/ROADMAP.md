# Roadmap

Work only on the current phase. A phase is done when every "Done when" item is true.

## Phase 0 — Setup ← CURRENT

- On the Windows PC: Git, GitHub CLI (`gh`), JDK 21.
- Repo with the AI team files pushed to a private GitHub repo.
- `.env` created (Cults API key added by Foxeek, never committed).

**Done when:** `/start` works in Claude Code on the PC and the repo is on GitHub.

## Phase 1 — Sales Tracker (MVP)

- Explore the Cults GraphQL schema; save it to `docs/cults-schema.graphql`.
- Spring Boot app that fetches my creations, views and sales from the API.
- Store them in PostgreSQL.
- A REST endpoint and one simple dashboard page: per model — views, sales, conversion %, revenue per month; top models first.
- Daily sync with `@Scheduled`.
- Tests for the stats logic (conversion, revenue per month).
- Docker Compose (app + Postgres), deployed on the home server (clone from GitHub, `docker compose up -d`).

**Done when:** the dashboard runs on the home server, opens on the phone over Tailscale, and its numbers match the Cults dashboard.

## Phase 2 — Agent Chats

- One page per agent in the web app: team-lead, java-tutor, listing-writer.
- The server calls Claude Code in headless mode (`claude -p --model claude-sonnet-5-5`) with the agent's instructions from `.claude/agents/`, and keeps the conversation (session id) so a chat can continue.
- Chat history stored in PostgreSQL.
- Fallback if Claude Code v2.0.0 on the server stops working: the Anthropic API with an API key (paid per token) — decide then.

**Done when:** Foxeek can ask the java-tutor a question from his phone while the PC is off, and get an answer that knows the project.

## Phase 3 — Model Catalog

- Entities: Model, Family, Status (Idea → Designed → Printed → Published).
- CRUD + import of `docs/MODELS.md`.
- Link published models to their Cults stats from Phase 1.
- Button "generate new ideas" (team-lead agent via Phase 2), ideas land in the catalog as status Idea for Foxeek to approve or reject.

**Done when:** the spreadsheet is no longer needed.

## Phase 4 — Listing Generator

- Generate title, description and tags from catalog data (listing-writer agent).
- Publish or update listings through the API **only if** the schema has the mutations for it. If not, export text for copy-paste.

**Done when:** a new listing takes under 5 minutes.

## Phase 5 — CAD Orchestration

- A small worker on the PC asks the server for CAD jobs when the PC is on, runs the Fusion script with the model's parameters, and uploads the STL/STEP files back.

**Done when:** approving a model in the catalog leads to all its variants being generated without manual steps.
