# Decisions

## D1 — Java 21 + Spring Boot + PostgreSQL (2026-12-06, changed 2026-12-06)
Why: it is what Foxeek learns at EPAM, and it is what junior Java jobs ask for.
Changed: Java 17 → Java 21. The server now runs Debian 13, where 21 is the default JDK, so it installs with one `apt` command.

## D2 — Foxeek writes the core logic (2026-12-06)
AI writes boilerplate, configs and skeletons, and reviews code. Core logic and tests are Foxeek's.
Why: the project must teach Java, not only work.

## D3 — Tasks live in docs/BACKLOG.md (2026-12-06)
Why: no extra tools to set up. Move to GitHub Issues later.

## D4 — Everything in English (2026-12-06)
Chat, code, commits, docs. AI adds "English fixes" to replies.

## D5 — CAD stays in Fusion 360 (Python API) (2026-12-06)
Java only starts scripts and collects files.
Why: Fusion's API is Python; no reason to fight it.

## D6 — Secrets only in .env (2026-12-06)
`.env` is git-ignored. Never commit or print a key.

## D8 — Server is the main place, PC is for CAD only (2026-12-06) — REPLACED by D9
Repo, app, database and main Claude Code sessions run on the home server (SSH + tmux). Fusion 360 work runs on the PC. Git keeps them in sync.
Why: Foxeek wants the system to live on the server; Fusion only runs on Windows.

## D7 — Modular Phone Farm standard (2026-12-06)
Pitch 15 mm, modules 2/3/5/10, sliding dovetail, M8 rods for floors, 120 mm fan module = 8 pitches.
Why: one system instead of many separate racks; higher price per sale.

## D9 — Main AI sessions run in the cloud; the server only runs the app (2026-12-06)
Replaces D8.
- Main Claude Code sessions (team-lead, java-tutor, listing-writer) run as cloud sessions in the Claude app.
- The home server (Debian 13, Java 21, no AVX) runs only the Spring Boot app and PostgreSQL, and pulls code from GitHub.
- **Never run `claude update` on the server.** No Claude Code install or upgrade there.
- CAD stays in a session on the Windows PC (see D5).
- GitHub is the single sync point: a cloud session pushes a branch and opens a pull request; the server and the PC `git pull`.

Why: the old Core 2 server is too slow and too small (8 GB RAM, no AVX) to run AI sessions well, and SSH + `tmux` adds a step before every session. Cloud sessions start from any device and keep the server free for the app. The cost: a cloud session's container is temporary, so unpushed work is lost — always push before the session ends.
