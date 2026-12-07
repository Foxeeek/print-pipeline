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

The team-lead agent splits Phase 1 into tasks when Phase 0 is done.

## Parking lot (ideas, not now)

- New home server with an AVX2 CPU (any used Intel 4th gen or newer, e.g. OptiPlex 7020/9020 or a 1L "Micro" PC, roughly 200–400 zł): runs the newest Claude Code and Remote Control, and uses less power. First thing to buy with Cults money.
- The old folder `~/print-pipeline` on the server (from the first setup, never pushed) can be deleted once the server clones the repo from GitHub in Phase 1.
- Move tasks from this file to GitHub Issues.
- Printables as a second platform.
- Online payment in the shop (Phase 4 takes orders only, D10).
- Modular Phone Farm system as its own product line (tracked in docs/MODELS.md, standard in D7).
- Pharma validation templates (URS, IQ/OQ/PQ) on Etsy/Gumroad.
- Summary of Foxeek's old EPAM tutor chat as `docs/learning-history.md`, so the java-tutor knows what he already covered.
