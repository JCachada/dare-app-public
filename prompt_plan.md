# Dare App Blueprint

## 1. Detailed Blueprint

### 1.1 Tech‑Stack & Tooling

| Area | Choice | Rationale |
| ---- | ------ | --------- |
|      |        |           |

| **Mobile**          | **Android / Kotlin / Jetpack Compose**                          | Modern declarative UI; fast iteration; Google Play reach                           |
| ------------------- | --------------------------------------------------------------- | ---------------------------------------------------------------------------------- |
| **Backend**         | **TypeScript + NestJS, PostgreSQL**                             | Strong typing, modular DI, WebSocket support; SQL schemas map directly to entities |
| **Realtime / Sync** | WebSocket gateway + REST                                        | Low‑latency push with simple pull‑on‑open fallback                                 |
| **Auth / Identity** | Anonymous UUID per device + session UUID pairing                | Mirrors _Device_ and _Session_ entities                                            |
| **CI/CD**           | GitHub Actions → Play Console + Fly.io                          | Automates tests, migrations, container deploy                                      |
| **Testing**         | JUnit 5 (Android); Jest & Supertest (backend); Playwright (E2E) | Full pyramid coverage                                                              |

### 1.2 System Architecture

```
Android App (Compose)
     │    ▲  WebSocket
     ▼    │  REST
NestJS API Gateway  ──┬── Business Services  ──┬── PostgreSQL (RDS)
                      │                       └── AuditLog Writer
                      ├── Notification Worker ──▶  Firebase FCM
                      └── Metrics & Logs  ───▶  Grafana/Loki
```

### 1.3 Domain Model Mapping

PostgreSQL tables map 1‑to‑1 with the spec’s entities (primary keys are `UUID`). Triggers write to an **AuditLog** table and Kafka topic for analytics.

### 1.4 API Surface (v1)

`/sessions`, `/devices`, `/dares`, `/prizes`, `/points`, `/notifications`, `/notification‑preferences` — all versioned under `/api/v1`.

### 1.5 Mobile Layers

- **data** – Retrofit + OkHttp repository, Room cache (offline‑future).
- **domain** – use‑cases & sealed classes for states.
- **ui** – Compose screens per role.
- **sync** – lifecycle‑aware WebSocket client, fallback polling.

### 1.6 Security & Limits

- Row‑level security filters by `session_id`.
- API guards enforce “max 20 active dares/prizes”, “max 5 proposed”, etc.
- Rate‑limit per‑device ID to prevent abuse.

### 1.7 Observability

OpenTelemetry traces, structured JSON logs, Prometheus metrics (requests, errors, sync latency).

### 1.8 CI/CD Flow

1. Push → lint + unit tests.
2. Build docker image; run integration tests.
3. Auto‑migrate staging DB; deploy preview backend & internal Play Store track.
4. Manual approvers promote to prod.

---

## 2. Right‑Sized Iteration Plan

### Pass 1 – Milestones (7 sprints)

| #     | Milestone               | Key Outcome                                            |
| ----- | ----------------------- | ------------------------------------------------------ |
| **0** | **Scaffold & CI**       | Monorepo, running tests, empty Android & Nest services |
| **1** | **Pairing Core**        | Session + Device models, QR/UUID scan, role lock       |
| **2** | **Dares & Prizes CRUD** | Propose ➜ approve/edit, permission tests               |
| **3** | **Points & Audit**      | Points ledger, award endpoint, audit writer            |
| **4** | **Notifications**       | In‑app center, WebSocket pushes, FCM toggles           |
| **5** | **Validation & Limits** | Caps, TTL jobs, rejection cleanup, error UX            |
| **6** | **Polish & Release**    | Filtering, empty states, Play Store assets             |

### Pass 2 – Tasks (sample)

1. Init GitHub monorepo (`mobile/`, `backend/`, `.github/workflows/`).
2. Set up NestJS project with E2E harness (Supertest).
3. Spin up local PostgreSQL via docker‑compose; add `shared/.env.sample`.
4. Scaffold Android project; enable Compose, detekt, ktlint.
5. Dummy health‑check API + Retrofit call passing CI.
6. Configure GitHub Actions matrix.
7. Draft CONTRIBUTING.md and commit hooks.

1) **Backend**: `sessions`, `devices` tables & entities with migration SQL.
2) DTOs & validation pipes for `POST /sessions`, `POST /devices`.
3) Tests: role immutability, multi‑device support.
4) **Mobile**: “Pick Role” screen → call `/sessions` OR scan QR.
5) Generate/parse QR `{ sessionId, role }`.
6) Persist role & deviceId in SharedPreferences.
7) Reset pairing flow with confirmation.
8) Integration test: two emulators join same session.

_(Milestones 2‑6 follow with 6‑9 granular tasks each.)_

---

## 3. Code‑Generation LLM Prompts

> Copy‑paste each fenced block into a code‑gen model (e.g. GPT‑4o‑coder).\
> Every later prompt builds strictly on artefacts from earlier ones.

### Implementation Status

- ✅ **Prompt 1** – Initialise Monorepo & CI - **COMPLETED**
- ✅ **Prompt 2** – Session & Device Schema + API - **COMPLETED**
- ✅ **Prompt 3** – Dares & Prizes Models - **COMPLETED**
- 🔄 **Prompt 4** – Points, AuditLog & Award Flow - _Backend COMPLETED, Mobile pending_
- ⏳ **Prompt 5** – WebSocket Sync & In‑App Notifications - _Pending_
- ⏳ **Prompt 6** – Validation Rules, TTL Jobs & Error UX - _Pending_
- ⏳ **Prompt 7** – Final Polish & Store Release - _Pending_
- ⏳ **Prompt 8** – Cross‑Module Wiring & Regression Suite - _Pending_
- ⏳ **Prompt 9** – Post‑MVP Maintenance Blueprint - _Pending_

---

### Prompt 1 – Initialise Monorepo & CI

```text
You are an expert DevOps + TS/Kotlin engineer.

**Goal:** Set up a monorepo for Dare App (Android + NestJS) with passing CI.

1. Create folders: backend/, mobile/, .github/workflows/.
2. In backend/, run `nest new api --package-manager npm --skip-git`.
3. Install dependencies: class-validator, class-transformer, pg, typeorm, supertest, ts-jest.
4. Configure TypeORM data-source pointing to env vars (host/user/pass/db), default to `localhost`.
5. Add a docker-compose.yml at repo root spinning `postgres:16-alpine` with port 5432 and env vars matching the API.
6. Create simple HealthController at `GET /health` returning `{ ok: true }`.
7. Add backend jest unit test asserting 200 OK.
8. In mobile/, run `./gradlew init` Kotlin DSL, enable Jetpack Compose, minSdk 24.
9. Add a simple AndroidInstrumented test checking that the context packageName equals `com.dareapp`.
10. Create a GitHub Actions workflow:
   * Job matrix: `backend-unit`, `backend-e2e`, `android-unit`.
   * Service container postgres for backend jobs.
   * Cache Gradle & npm.
11. Ensure `npm test` and `./gradlew test` pass in CI.
12. Commit with message “chore: scaffold repo & CI”.

Return only the diff (unified) for new/changed files.
```

### Prompt 2 – Session & Device Schema + API

```text
Context: Repo from Prompt 1. Database running via docker-compose.

**Task:** Implement Session + Device pairing core.

Backend steps
1. Add `sessions` and `devices` entities in `src/entities/`.
2. `Session` fields: id (uuid pk), createdAt, darerFriendlyName, dareDoerFriendlyName, createdByDeviceId.
3. `Device` fields: id (uuid pk), sessionId (fk), role (enum: DARER|DOER), friendlyName, lastSeenAt.
4. Write migrations.
5. POST `/sessions` – body: `{ role, friendlyName }`. Response: `{ sessionId, deviceId, role }`.
6. POST `/devices` – body: `{ sessionId, role, friendlyName }`. Must error 409 if session locked for that role.
7. Add unit & integration tests (Supertest) for: happy path, duplicate role, invalid session.

Mobile steps
8. Create `data/session/SessionApi.kt` Retrofit interface for above endpoints.
9. Build Compose “PickRoleScreen”: two buttons (Darer, Dare Doer). On click → calls `/sessions`; on success navigate to “PairingScreen” which shows QR with session UUID.
10. Use `androidx.camera` + MLKit barcode scanner to scan a QR and POST `/devices`.
11. Persist device & session IDs in `DataStore`.

Deliverables
* Updated entity code, migrations, controllers, tests, Compose screens.
* All new Kotlin & TS files must include unit tests.

Return the full patch.
```

### Prompt 3 – Dares & Prizes Models

```text
Implement Dare and Prize CRUD with permission rules.

Backend
1. Entities `Dare`, `Prize` (see Dare App spec for fields & states).
2. State transition service enforcing valid moves + duplicate active dare check.
3. Endpoints:
   * POST /dares  (role = DOER propose, DARER create active)
   * PATCH /dares/:id (DARER can approve/reject/edit)
   * POST /prizes
   * PATCH /prizes/:id
   * GET lists with ?state & sessionId filters.
4. Unit tests for transitions, validation, and limit caps (20 active, 5 proposed).

Mobile
5. Domain models mirroring backend enums.
6. Compose screens: DareListScreen, DareDetailBottomSheet, AddDareDialog. Swipe-to-approve if role=Darer.
7. Repository pulls via `/dares?state=active&session_id=…` on screen open.

Return only diff.
```

### Prompt 4 – Points, AuditLog & Award Flow

```text
Add Points ledger and AuditLog.

Backend
1. Create entity `Points` (sessionId pk, currentTotal).
2. Endpoint POST `/points/award` – body: `{ sessionId, dareId, points }`. Only DARER can award when Dare.state == COMPLETED. Increment Points.currentTotal atomically.
3. Insert corresponding AuditLog event for every endpoint mutating state (generic `logEvent()` decorator).
4. Jest tests: concurrent award calls, audit entry presence.

Mobile
5. Show total points in toolbar badge.
6. After Dare marked COMPLETE on Doer device, poll until state update then trigger snack “Awaiting approval…”.
7. Darer device shows dialog to set points and award.

Return diff.
```

### Prompt 5 – WebSocket Sync & In‑App Notifications

```text
Goal: Realtime updates + notification center.

Backend
1. NestJS Gateway at `/ws/:sessionId/:deviceId` emitting events `{ type, payload }`.
2. On DB entity change, publish event to channel.
3. Notifications entity + POST /notifications on each cross-role action.
4. Implement `/notifications` GET and mark-read endpoints.

Mobile
5. Add WebSocket client (OkHttp) reconnecting with backoff.
6. Shared flow `SyncEvent`, reducers update Room cache.
7. Build NotificationCenterScreen with “Mark all as read”.

Tests
8. E2E Playwright: two headless emulators, propose-approve flows show live updates.

Return patch.
```

### Prompt 6 – Validation Rules, TTL Jobs & Error UX

```text
Backend
1. Cron job (Nest Schedule) daily to hard-delete sessions inactive > 90 days and proposals rejected > 30 days.
2. Guards for limits (max 20 active dares / prizes).
3. Global ExceptionFilter mapping to error codes used by mobile.

Mobile
4. Error screens for: offline, invalid session, entity limit, unauthorized. Use Lottie animation for offline.
5. Add SettingsScreen with notification toggles persisted to `/notification_preferences`.

Return diff.
```

### Prompt 7 – Final Polish & Store Release

```text
Tasks

1. Implement sorting (creationDate, points, A-Z) & filtering (comments >0, points range, proposer) locally.
2. Empty state illustrations with Material Icons.
3. Replace placeholder assets with finalized Branding (provided in /assets).
4. Write Play Store listing scripts: fastlane supply metadata, screenshots via `ui-test-screenshot` rule.
5. Switch backend to Fly.io with `fly.toml`, GitHub Action deploy on tag pattern `v*.*.*`.
6. Bump versionCode & versionName.

Return diff and release notes template.
```

### Prompt 8 – Cross‑Module Wiring & Regression Suite

```text
Wire everything and harden.

1. Add SmokeTest in Playwright spinning two web‑socket clients, completing a full dare cycle, asserting points and notifications.
2. Ensure Android instrumentation test seeds backend via new `/test/seed` endpoint.
3. Run `npm run test:e2e && ./gradlew connectedCheck` in CI.
4. Update README with architecture diagram (ASCII) and setup commands.

Return patch and updated README section only.
```

### Prompt 9 – Post‑MVP Maintenance Blueprint

```text
Produce docs/ROADMAP.md outlining: offline‑first queue, multi‑Doer support, media attachments, admin analytics. Include ADR (architectural decision record) template.

Return new files only.
```
