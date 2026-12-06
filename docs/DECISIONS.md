# Decisions

## D1 — Java 17 + Spring Boot + PostgreSQL (2026-12-06)
Why: it is what Foxeek learns at EPAM, and it is what junior Java jobs ask for. Java 17 is the Debian 12 default, so it installs with one `apt` command on the server.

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

## D8 — Server is the main place, PC is for CAD only (2026-12-06)
Repo, app, database and main Claude Code sessions run on the home server (SSH + tmux). Fusion 360 work runs on the PC. Git keeps them in sync.
Why: Foxeek wants the system to live on the server; Fusion only runs on Windows.

## D7 — Modular Phone Farm standard (2026-12-06)
Pitch 15 mm, modules 2/3/5/10, sliding dovetail, M8 rods for floors, 120 mm fan module = 8 pitches.
Why: one system instead of many separate racks; higher price per sale.
