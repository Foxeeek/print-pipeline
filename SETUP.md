# First-time setup (Phase 0) — instructions for Claude Code

Foxeek: open this folder in the Claude Code desktop app and write: **"Follow SETUP.md"**.

Claude: read CLAUDE.md and everything in docs/ and .claude/ first. Then do the steps below with Foxeek, one by one. Explain each step in one short line of simple English. **Ask before you install anything.** Stop and ask only if something fails or you need a login or password.

1. **Check the tools on this Windows PC:** `git --version`, `gh --version`, `java -version` (need 21). Install what is missing with winget, after asking:
   - `winget install Git.Git`
   - `winget install GitHub.cli`
   - `winget install EclipseAdoptium.Temurin.21.JDK`
   Maven is not needed: Phase 1 will use the Maven wrapper (`mvnw`).
   A new terminal may be needed after installing, so the new commands are found.
2. **Secrets:** create `.env` from `.env.example` with empty values. Foxeek adds his Cults username and API key himself. Check that `.env` is in `.gitignore` and is not tracked.
3. **Git:** ask Foxeek for his git name and email, set them, then `git init -b main` and commit everything with the message "Add AI team setup".
4. **GitHub:** help Foxeek log in with `gh auth login` (GitHub.com → HTTPS → browser). Then create the PRIVATE repo and push:
   `gh repo create print-pipeline --private --source=. --push`
   If a repo with this name already exists on his account, add it as `origin` and push to it instead.
5. **Check the team:** confirm that the `/start` and `/wrap` commands and the 4 agents in `.claude/agents/` are visible.
6. **Update memory:** mark the Phase 0 tasks in `docs/BACKLOG.md` as Done **only if they really are** (P0-01 stays Ready until the key is in `.env`), add an entry to `docs/PROGRESS.md`, commit and push.
7. **Report** in max 8 lines: done / not done / what Foxeek must do himself. Then run `/start`.

Rules: never print or commit secrets. Do not write Phase 1 code yet. Do not touch the server in this setup.
