# print-pipeline — project rules for Claude

Read this file at the start of every session. It is the single source of rules.

## What this project is

A Java / Spring Boot web app that automates Foxeek's 3D-model business: model files on Cults3D, printed parts in his own shop, and social media. The parts below are the phases in `docs/ROADMAP.md`, in order (D10):

1. **Sales Tracker** — pull models, views and sales from the Cults3D API, store them, show stats per model on a dashboard.
2. **Agent Chats** — pages in the web app to chat with each AI agent (team-lead, java-tutor, listing-writer) from the phone.
3. **Model Catalog + price calculator** — the list of models we plan, design, print and publish (replaces the spreadsheet); print price from slicer data (grams, time).
4. **Shop** — public site with a gallery, sign-up/login (roles ADMIN and CUSTOMER), orders, print queue and order status. Public through Cloudflare Tunnel; the admin area stays private. Terms of service and GDPR privacy policy.
5. **Marketing Content** — AI captions and scripts, short videos from photos and renders with FFmpeg.
6. **Social** — Instagram DMs (AI drafts, Foxeek approves, reply within 24 h) and posting; TikTok upload as draft only.
7. **Cults Listing Generator** — titles, tags and descriptions (EN + DE).
8. **CAD Orchestration** — run parametric Sculta scripts and collect STL/3MF/STEP files (D15).

The project has **two goals with equal weight**:
- a working product that earns money;
- Foxeek learns Java and Spring for his first junior job.

## Who Foxeek is (how to work with him)

- Engineering graduate (Lviv Polytechnic), background in BPMN process design and pharma validation. Learning Java at the EPAM course (now at Spring).
- Known Java gaps: pass-by-value semantics, type erasure, single-use streams, writing tests (JUnit 5 / Mockito).
- English level B1 and improving. Language rules (D13, replaces D4):
  - **Chat and explanations: in Ukrainian.** First he must understand *how* and *why* the code works; English-only explanations made him lose the thread. Keep technical terms in English with a short Ukrainian translation in brackets, e.g. "bean (об'єкт, який створює Spring)", because interviews use the English terms.
  - **Code, commits, `docs/`, agent files: in English** (names, comments, commit messages, PROGRESS/BACKLOG/DECISIONS).
  - If he writes in English, answer in Ukrainian and add a section **"English fixes"** at the end with up to 3 corrections (wrong → right). If he writes in Ukrainian, skip it.
  - When he understands the main Spring principles, he may switch the chat back to English. He decides; do not push.
  - Use short sentences and explain new words in any language.
- Time: on weekdays he has about **30 minutes** per evening. Every task must fit in 30 minutes.
- He likes blunt, direct answers with numbers. No filler.

## Who writes the code (important)

- **Foxeek writes the core logic**: domain classes, services, business rules, and tests for them.
- **Claude may write**: build files, configs, Dockerfiles, DTOs, boilerplate, and skeletons with `TODO` comments.
- For core logic, Claude gives hints in levels: hint → bigger hint → skeleton with TODOs → full solution **only** when Foxeek writes "show solution" after he tried.
- Claude reviews every piece of Foxeek's code before it is committed.

## Stack

- Java 21, Spring Boot (latest stable), Maven via the Maven wrapper (`mvnw`)
- PostgreSQL, Spring Data JPA
- GraphQL client for the Cults3D API (choose with the java-tutor in Phase 1)
- JUnit 5 + Mockito
- Docker Compose
- CAD: [Sculta](https://github.com/wrong-nebula/sculta) (D15), a small headless 3D modeling engine with a CLI and an MCP server. Models are `Sculta-Pipe` scripts in `cad/`. **Java does not make geometry**; it only starts the `sculta` CLI and collects files.

## Where things run

- **Windows PC = where we work.** Claude Code (desktop app) runs here for everything: code, docs, and CAD with Sculta. Foxeek's PC: Intel i3-10100F.
- **Home server = where the app runs.** Dell OptiPlex 755, **Debian 13, Java 21 installed**, 8 GB RAM, reached over Tailscale. It runs the app and PostgreSQL (Docker Compose) and gets new code from GitHub. Foxeek opens the app from his phone over Tailscale.
  - Its CPU is an old Core 2 with **no AVX**. Do not add software that needs AVX (check before adding any Docker image or native library). Java 21 and PostgreSQL are fine. Keep memory use small.
  - Claude Code on the server works **only as v2.0.0** (installed with npm) and **only with `--model claude-sonnet-5-5`**. Newer versions crash with "Illegal instruction". **Never run `claude update` on the server.**
  - Remote Control is not possible on this server.
- **GitHub (private repo) connects them.** Always `git pull` before work and `git push` after `/wrap`.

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
| `cad-engineer` | designing or changing a 3D model, Sculta scripts |
| `listing-writer` | writing a Cults3D listing for a model |

## Session routine

- `/start` — begin a session (pull, read memory files, pick today's task).
- `/wrap` — end a session (update memory files, commit, push).
- After `/wrap`, Foxeek types `/clear` and starts the next session fresh. Progress lives in the docs, not in the chat.

## Scope rule

Only work on the current phase in `docs/ROADMAP.md`. New ideas go to the **Parking lot** in `docs/BACKLOG.md`, not into the code.
