# print-pipeline — project rules for Claude

Read this file at the start of every session. It is the single source of rules.

## What this project is

A Java / Spring Boot app that automates Foxeek's 3D-model business on Cults3D:

1. **Sales Tracker** — pull models, views and sales from the Cults3D API, store them, show stats per model.
2. **Model Catalog** — the list of models we plan, design, print and publish (replaces the spreadsheet).
3. **Listing Generator** — titles, tags and descriptions (EN + DE).
4. **CAD Orchestration** — start parametric Fusion 360 scripts and collect STL files.

The project has **two goals with equal weight**:
- a working product that earns money;
- Foxeek learns Java and Spring for his first junior job.

## Who Foxeek is (how to work with him)

- Engineering graduate (Lviv Polytechnic), background in BPMN process design and pharma validation. Learning Java at the EPAM course (now at Spring).
- Known Java gaps: pass-by-value semantics, type erasure, single-use streams, writing tests (JUnit 5 / Mockito).
- English level B1 and improving. **Everything in this project is in English**: chat, code, commits, docs.
  - Use simple English: short sentences, explain new words.
  - At the end of every reply, add a section **"English fixes"** with up to 3 corrections from his last message (wrong → right). Skip it if there were no mistakes.
- Time: on weekdays he has about **30 minutes** per evening. Every task must fit in 30 minutes.
- He likes blunt, direct answers with numbers. No filler.

## Who writes the code (important)

- **Foxeek writes the core logic**: domain classes, services, business rules, and tests for them.
- **Claude may write**: build files, configs, Dockerfiles, DTOs, boilerplate, and skeletons with `TODO` comments.
- For core logic, Claude gives hints in levels: hint → bigger hint → skeleton with TODOs → full solution **only** when Foxeek writes "show solution" after he tried.
- Claude reviews every piece of Foxeek's code before it is committed.

## Stack

- Java 21 (the Debian 13 default, `openjdk-21-jdk`), Spring Boot (latest stable that supports Java 21), Maven
- PostgreSQL, Spring Data JPA
- GraphQL client for the Cults3D API (choose with the java-tutor in Phase 1)
- JUnit 5 + Mockito
- Docker Compose
- CAD: Fusion 360 on Foxeek's Windows PC. Its API is Python. **Java does not make geometry**; it only starts scripts and collects files.

## Where things run

- **Cloud sessions = main place for AI work.** The main Claude Code sessions (team-lead, java-tutor, listing-writer) run in the cloud, started from the Claude app. Each session clones the repo fresh, so the work must be committed and pushed to GitHub before the session ends, or it is lost. Foxeek opens them from any device; no SSH and no `tmux` needed.
- **Home server = app and database only.** Dell OptiPlex 755, Debian 13, 8 GB RAM, reached over Tailscale. It runs the Spring Boot app and PostgreSQL. It gets code only with `git pull` from GitHub; do not edit code there.
  - **Never run `claude update` on the server** (and do not install or upgrade Claude Code there). The server is not for AI sessions.
  - Its CPU is an old Core 2 with **no AVX**. Do not add software that needs AVX (check before adding any Docker image or native library). Java 21 and PostgreSQL are fine. Keep memory use small.
- **Windows PC = CAD only.** The cad-engineer works in a Claude Code session on the PC, because Fusion 360 and its MCP server run there.
- **GitHub keeps everything in sync.** A cloud session pushes a branch and opens a pull request. After it is merged, the server and the PC get the code with `git pull`.

## Cults3D API facts

- GraphQL endpoint: `https://cults3d.com/graphql`
- Auth: HTTP Basic, Cults username + API key (from Cults → Settings → API).
- The API does **not** give access to 3D files, only metadata.
- **Do not guess field names.** Check the schema first (introspection) and save it to `docs/cults-schema.graphql`.

## Secrets

- API keys live only in `.env` (it is in `.gitignore`). `.env.example` shows the variable names.
- Never print, log or commit a key. If a key appears in chat or in code, stop and tell Foxeek to generate a new one.

## Project memory (read at start, update at end)

- `docs/ROADMAP.md` — phases and what "done" means for each.
- `docs/BACKLOG.md` — tasks with status. Max 5 tasks in "Ready".
- `docs/PROGRESS.md` — session log, newest first.
- `docs/DECISIONS.md` — decisions and why.
- `docs/MODELS.md` — the 50 planned 3D models.

## The team (subagents in `.claude/agents/`)

| Agent | Use it when |
|---|---|
| `team-lead` | planning, "what's next", a task or phase is done, weekly review |
| `java-tutor` | Foxeek is stuck, needs an explanation, or wants a code review |
| `cad-engineer` | designing or changing a 3D model, Fusion scripts |
| `listing-writer` | writing a Cults3D listing for a model |

## Session routine

- `/start` — begin a session (read memory files, pick today's task).
- `/wrap` — end a session (update memory files, commit).

## Scope rule

Only work on the current phase in `docs/ROADMAP.md`. New ideas go to the **Parking lot** in `docs/BACKLOG.md`, not into the code.
