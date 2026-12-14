# Roadmap

**Rule: finish each phase before starting the next.** A phase is done when every "Done when" item is true. Work only on the current phase; new ideas go to the Parking lot in `docs/BACKLOG.md`.

Not planned for now: Allegro (see D10).

## Phase 0 — Setup ✓ DONE (2026-12-07)

- On the Windows PC: Git, GitHub CLI (`gh`), JDK 21.
- Repo with the AI team files pushed to a private GitHub repo.
- `.env` created (Cults API key added by Foxeek, never committed).

**Done when:** `/start` works in Claude Code on the PC and the repo is on GitHub.

## Phase 1 — Sales Tracker (MVP) ← CURRENT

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

## Phase 3 — Model Catalog + price calculator

- Entities: Model, Family, Status (Idea → Designed → Printed → Published).
- CRUD + import of `docs/MODELS.md`.
- Link published models to their Cults stats from Phase 1.
- Button "generate new ideas" (team-lead agent via Phase 2), ideas land in the catalog as status Idea for Foxeek to approve or reject.
- Price calculator for printed parts, from slicer data: filament grams and print time per model.
  - Cost = grams × filament price per kg + print hours × hourly rate (power, wear). Price = cost + margin.
  - Filament price, hourly rate and margin are settings, not hard-coded.
  - Tests for the calculator.

**Done when:** the spreadsheet is no longer needed, and for 3 real models the calculator gives the same cost and price as a hand calculation.

## Phase 4 — Shop

- Public site: home page and a gallery of works (photos of printed models from the catalog).
- Sign-up and login with Spring Security. Roles: `ADMIN` (Foxeek) and `CUSTOMER`. Passwords stored hashed.
- Customer account: profile, my orders, order status. A customer can delete their account and data (GDPR).
- Orders: a customer orders a model; the price comes from the Phase 3 calculator. No online payment in this phase (D10).
- Print queue (admin): all orders in order, and Foxeek changes the order status (for example New → Printing → Shipped → Done).
- Public access through Cloudflare Tunnel on Foxeek's domain (no open ports on the router). The admin area is not routed through the tunnel; it opens only over Tailscale.
- Terms of service and a GDPR privacy policy (what data, why, how long, how to delete it). Claude drafts them, Foxeek checks them.
- Tests for the security rules (a `CUSTOMER` cannot open admin pages or other customers' orders).
- Check the AVX rule before adding `cloudflared`.

**Done when:** from a phone on mobile data (no Tailscale), a new person opens the site on Foxeek's domain, signs up, places an order and sees its status; Foxeek sees the order in the print queue and changes its status; admin pages do not open from the internet; the terms and the privacy policy are online.

## Phase 5 — Marketing Content

- AI captions and short video scripts per model (agents from Phase 2).
- Short vertical videos from photos and renders with FFmpeg (slides, simple motion, text).
- Files saved with the model in the catalog.
- Check the AVX rule for FFmpeg; keep videos short so the old server CPU can make them.

**Done when:** for one model, one click makes a caption and a short vertical video from its photos, and both are good enough to post without editing.

## Phase 6 — Social

- Instagram DMs through the official Instagram API: new DMs show in the app, an agent writes a draft, Foxeek edits and approves it, and only then it is sent. Nothing is sent without approval.
- Replies within 24 hours of the customer's last message (Instagram's messaging window); the app shows how much time is left.
- Instagram posting: publish a post or reel from Phase 5 content through the API.
- TikTok: upload a video as a **draft only**; Foxeek finishes and posts it in the TikTok app.
- Needs: Instagram professional account, Meta developer app, TikTok developer app. Tokens only in `.env`.

**Done when:** a test DM gets an AI draft in the app, Foxeek approves it and the reply arrives on Instagram; one post is published from the app; one video lands in TikTok drafts; no message is ever sent without approval.

## Phase 7 — Cults Listing Generator

- Generate title, description and tags from catalog data (listing-writer agent).
- Publish or update listings through the API **only if** the schema has the mutations for it. If not, export text for copy-paste.

**Done when:** a new listing takes under 5 minutes.

## Phase 8 — CAD Orchestration

- The app runs the model's Sculta script with the model's parameters (`sculta eval --strict --unit mm ...`) and stores the STL/3MF/STEP files with the model (D15).
- Where it runs: on the home server if the `sculta` Linux binary works on its old CPU (AVX check, see D15); otherwise a small worker on the PC asks the server for CAD jobs when the PC is on.

**Done when:** approving a model in the catalog leads to all its variants being generated without manual steps.
