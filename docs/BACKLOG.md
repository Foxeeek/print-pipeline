# Backlog

Statuses: Ready | In progress | Done | Blocked. Max 5 tasks in Ready. Every task ≤30 min.

## Phase 0 — Setup

### P0-01 Generate the Cults API key
Status: Ready
Why: every API call needs it.
Acceptance criteria:
- [ ] Key generated in Cults → Settings → API
- [ ] Saved in a password manager
- [ ] `.env` created from `.env.example` with username and key (file is NOT committed)
Java practice: none (setup).
Size: S

### P0-02 Install JDK 17, Maven, git and tmux on the server
Status: Ready
Why: the app is built and run on the server.
Acceptance criteria:
- [ ] `sudo apt install openjdk-17-jdk maven git tmux` done
- [ ] `java -version` shows 17
- [ ] `mvn -version` works
Java practice: none (setup).
Size: S

### P0-03 First `/start` and `/wrap` in Claude Code
Status: Ready
Why: check that the AI team works.
Acceptance criteria:
- [ ] `/start` shows today's task
- [ ] `/wrap` adds an entry to docs/PROGRESS.md and makes the first commit
Java practice: none (setup).
Size: S

## Phase 1 — Sales Tracker

The team-lead agent splits Phase 1 into tasks when Phase 0 is done.

## Parking lot (ideas, not now)

- Move tasks from this file to GitHub Issues.
- Printables as a second platform.
- Modular Phone Farm system as its own product line (design is in Phase "CAD", tracked in docs/MODELS.md).
- Pharma validation templates (URS, IQ/OQ/PQ) on Etsy/Gumroad.
