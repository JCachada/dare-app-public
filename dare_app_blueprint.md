Below is the complete, end-to-end spec for the Dare App project as a single Markdown file.

---

# Dare App Project Blueprint

This file contains:

1. **Phase 1:** High-level blueprint
2. **Phase 2:** Iterative chunks (milestones)
3. **Phase 3:** Micro-steps & LLM prompts for each milestone (A–P)

---

## Phase 1: Blueprint

1. **Project Setup**

   - Choose tech stack (React Native + TypeScript mobile, Node.js + TypeScript backend).
   - Bootstrap monorepo, CI/CD, code style, linting, testing frameworks.

2. **Core Data Model & Persistence**

   - Design database schema for Session, Device, Dare, Prize, Points, Notification, AuditLog.
   - Create migrations and ORM models.

3. **Backend API**

   - Implement auth-less session pairing endpoints.
   - CRUD for Dares & Prizes with role-based validation.
   - Points awarding endpoint.
   - Notification preferences & delivery.
   - Real-time sync (WebSockets).

4. **Mobile App Structure**

   - Navigation flows for Darer vs. Doer.
   - Screens: pairing, home list, create/edit dare/prize, points, notifications, settings.

5. **Sync & Offline Handling**

   - Pull on screen mount.
   - Error handling, retry logic, TTL cleanup.

6. **Notifications (in-app & push)**

   - Notification center UI.
   - Push integration, preferences per event.

7. **Testing & QA**

   - Unit tests for model logic.
   - Integration tests for pairing & CRUD flows.
   - Manual/automated UI tests (Detox, emulator/device pairs).

8. **Release & Monitoring**

   - Deploy backend, publish mobile build.
   - Logging, analytics, crash reporting.

---

## Phase 2: Iterative Chunks (Milestones)

| Milestone                        | Description                                                 |
| -------------------------------- | ----------------------------------------------------------- |
| **A. Repo & CI**                 | Scaffold monorepo, configure CI, linters, test runners.     |
| **B. DB & Models**               | DB migrations, ORM, model tests.                            |
| **C. Session Pairing API**       | `/sessions`, `/devices`, tests for pairing/unpairing.       |
| **D. Dare CRUD**                 | Propose, edit, list; role checks, state transitions, tests. |
| **E. Prize CRUD**                | Same as Dare.                                               |
| **F. Points Logic**              | Award points endpoint, persistence, tests.                  |
| **G. Notification API**          | Preferences CRUD, list, read toggling, tests.               |
| **H. Mobile Scaffolding**        | Empty app, nav, role selection screen.                      |
| **I. Pairing Flow UI**           | QR code generation/scanning, session lock.                  |
| **J. Dare UI & Sync**            | List, create, state transitions, pull-on-open; unit tests.  |
| **K. Prize UI & Sync**           | As above for prizes.                                        |
| **L. Points & Notifications UI** | Balance display, notification center, prefs.                |
| **M. Error/Offline Handling**    | Fallback screens, retries, offline banner.                  |
| **N. Push Notifications**        | Integrate FCM/APNs, preferences toggle.                     |
| **O. End-to-End Testing**        | Full pairing → dare → complete → redeem scenario.           |
| **P. Release Setup**             | Staging deploy, Play Store pipeline, monitoring.            |

---

## Phase 3: Micro-Steps & LLM Prompts

Below are **prompts** for a code-generation LLM. Each prompt is self-contained, includes context, tasks, and tests. Feed in sequence A1 → P2.

---

### Milestone A: Repo & CI

```text
# Prompt A1: Initialize Repository & README
Context:
We’re starting the Dare App MVP, an Android app with a TypeScript backend. We need a monorepo to host both.
Task:
1. Initialize a Git repository with sensible `.gitignore`.
2. Create a top-level README.md summarizing the project, tech stack, and folder structure (`/backend`, `/mobile`).
3. Ensure CI folder (`.github/workflows/ci.yml`) exists but empty.
Testing:
- Verify that making an empty commit triggers no lint or test failures.
```

```text
# Prompt A2: Configure Package/Build Settings
Context:
Monorepo root exists. We will use Node.js for backend and React Native for mobile.
Task:
1. Add `package.json` at root with workspaces: `["backend", "mobile"]`.
2. In `/backend`, create `package.json` with scripts `lint`, `test`, `start`.
3. In `/mobile`, configure `package.json` for React Native starter.
Testing:
- Running `npm run lint` in both packages should exit zero (nothing to lint yet).
- Running `npm test` should pass with no tests.
```

```text
# Prompt A3: Linting Setup
Context:
We need consistent code style.
Task:
1. Install ESLint in `backend` and `mobile` workspaces.
2. Provide base configs (`.eslintrc.js`), enforce semicolons, 2-space indent.
3. Add lint script to CI workflow to run on push.
Testing:
- Introduce a tiny lint error (e.g. missing semicolon) and confirm `npm run lint` fails.
```

```text
# Prompt A4: Testing Framework Setup
Context:
We require automated tests.
Task:
1. In `backend`, install Jest and configure `jest.config.js`.
2. In `mobile`, install Jest + React Native preset and configure its `jest.config.js`.
3. Add sample test files (`__tests__/sanity.test.ts`) asserting `true === true`.
4. Update CI to run tests and report failures.
Testing:
- Confirm sample tests pass.
- Breaking test (assert `true === false`) should fail CI.
```

```text
# Prompt A5: CI Pipeline
Context:
We now have lint and tests configured locally.
Task:
1. In `.github/workflows/ci.yml`, define jobs:
   - `lint-backend`, `lint-mobile`
   - `test-backend`, `test-mobile`
2. Ensure matrix runs on Node 18.
Testing:
- Push a pull request and verify all four jobs run and pass.
```

---

### Milestone B: DB & Models

```text
# Prompt B1: Initial Migrations for Session & Device
Context:
We use PostgreSQL and TypeORM (or Prisma) in the backend.
Task:
1. Create migration for `Session` table: id (UUID PK), created_at (timestamp).
2. Create migration for `Device`: id (UUID PK), session_id (FK), role (enum), friendly_name, last_seen_at.
Testing:
- Run migrations against an empty DB; confirm tables exist with correct columns.
- Write a test that programmatically creates a Session and Device, then reads them back.
```

```text
# Prompt B2: ORM Models for Session & Device
Context:
Migrations applied; now map to code.
Task:
1. Define `Session` and `Device` entities/models in TypeScript.
2. Implement repository functions: `createSession()`, `addDeviceToSession()`.
Testing:
- Unit tests to call these functions and assert DB state matches.
```

```text
# Prompt B3: TTL Cleanup Logic
Context:
Inactive sessions older than 3 months must be deleted.
Task:
1. Implement a cron job or scheduled function to delete sessions where `last_seen_at < now() - 3 months`.
2. Ensure cascade deletes related Devices.
Testing:
- Seed a session with old `last_seen_at`, run cleanup, assert deletion.
```

```text
# Prompt B4: Migrations & Models for Dare & Prize
Context:
Session and Device tables exist. We now need Dare and Prize.
Task:
1. Create DB migrations:
   - `Dare` table: id (UUID PK), session_id (FK), description (text), state (enum: PROPOSED, ACTIVE, COMPLETED), created_at.
   - `Prize` table: id (UUID PK), session_id (FK), description (text), cost (int), created_at.
2. Run migrations.
3. In ORM, define `Dare` and `Prize` entities with the above fields.
Testing:
- Migration tool shows Dare and Prize tables.
- ORM layer can create/read a Dare and Prize tied to a session.
```

```text
# Prompt B5: State-Transition Tests for Dare
Context:
Dare model exists; state must flow PROPOSED→ACTIVE→COMPLETED.
Task:
1. In tests, attempt valid transitions:
   - PROPOSED → ACTIVE
   - ACTIVE → COMPLETED
2. Attempt invalid transitions:
   - PROPOSED → COMPLETED
   - COMPLETED → ACTIVE
3. Enforce via model validation or service layer.
Testing:
- Valid transitions succeed.
- Invalid transitions throw defined error.
```

```text
# Prompt B6: Migrations & Models for Points & Notification
Context:
We need to track points awarded and notifications generated.
Task:
1. Migration for `Points`:
   - id, session_id (FK), device_id (FK), dare_id (FK), amount (int), awarded_at.
2. Migration for `Notification`:
   - id, session_id (FK), device_id (FK), type (enum), payload (JSON), read (bool), created_at.
3. ORM entities for both.
Testing:
- Can create a Points record and a Notification record via ORM.
```

```text
# Prompt B7: Points-Awarding Logic & Tests
Context:
Points entity exists; need service endpoint.
Task:
1. Implement function `awardPoints(sessionId, deviceId, dareId, amount)`.
2. Persist Points record and update a `points_balance` field on Device.
3. Emit Notification of type `POINTS_AWARDED`.
Testing:
- Calling awardPoints creates Points, updates balance, and creates Notification.
```

```text
# Prompt B8: AuditLog Migration, Model & Tests
Context:
Every action should be audited.
Task:
1. Migration for `AuditLog`: id, session_id, device_id, action (string), metadata (JSON), timestamp.
2. ORM entity and helper to log.
3. Integrate logging into session pairing, dare/prize CRUD, points awarding.
Testing:
- Performing any CRUD operation inserts an AuditLog entry with correct metadata.
```

---

### Milestone C: Session Pairing API

```text
# Prompt C1: Session & Device Endpoints
Context:
DB/models ready for Session and Device.
Task:
1. Create REST controllers:
   - `POST /sessions` → create session, return sessionId.
   - `POST /sessions/:id/devices` → add device (role, name), return deviceId + QR payload.
2. Wire services.
Testing:
- API tests: hitting endpoints returns expected JSON and persists data.
```

```text
# Prompt C2: Unpairing & Listing Devices
Context:
Pairing endpoint works.
Task:
1. `DELETE /sessions/:id/devices/:deviceId` → remove device.
2. `GET /sessions/:id/devices` → list active devices.
Testing:
- Deleting device removes it; listing excludes deleted ones.
```

```text
# Prompt C3: Session Locking & TTL
Context:
Need to enforce TTL and prevent stale sessions.
Task:
1. At `GET /sessions/:id`, return 404 if `last_seen_at < now() - 3mo`.
2. Update `last_seen_at` on any device API call.
Testing:
- After simulating old `last_seen_at`, API returns 404.
- Fresh call updates timestamp.
```

```text
# Prompt C4: WebSocket Setup for Real-Time Sync
Context:
Clients will need real-time updates.
Task:
1. Add WebSocket at `/ws/:sessionId`.
2. Broadcast events on Dare/Prize/Points changes.
Testing:
- Opening WS and performing CRUD emits correct event JSON.
```

```text
# Prompt C5: API Documentation
Context:
Endpoints exist.
Task:
1. Generate OpenAPI spec covering all Session/Device routes.
2. Validate spec with sample requests.
Testing:
- Swagger UI loads and can call all endpoints successfully.
```

---

### Milestone D: Dare CRUD

```text
# Prompt D1: Create & List Dares
Context:
Session pairing works; Dare model exists.
Task:
1. `POST /sessions/:id/dares` with description → create PROPOSED Dare.
2. `GET /sessions/:id/dares` → list all dares.
Testing:
- Creating returns the new Dare in PROPOSED.
- Listing returns correct array.
```

```text
# Prompt D2: Edit & Delete Dare
Context:
Creating/listing done.
Task:
1. `PUT /sessions/:id/dares/:dareId` → update description only if state=PROPOSED.
2. `DELETE /sessions/:id/dares/:dareId` → only if PROPOSED.
Testing:
- Updating PROPOSED succeeds; updating ACTIVE or COMPLETED fails.
- Deleting PROPOSED removes; deleting others returns 400.
```

```text
# Prompt D3: Activate & Complete Dare
Context:
State-transition logic exists.
Task:
1. `POST /sessions/:id/dares/:dareId/activate` → PROPOSED→ACTIVE.
2. `POST /sessions/:id/dares/:dareId/complete` → ACTIVE→COMPLETED.
Testing:
- Valid calls change state.
- Invalid calls return errors.
```

```text
# Prompt D4: Role-Based Access
Context:
Each device has a role (Darer vs Doer).
Task:
1. Only Darer role can create/edit/delete/activate.
2. Only Doer can complete.
Testing:
- API returns 403 when role mismatch.
```

```text
# Prompt D5: Dare Audit Trails
Context:
AuditLog available.
Task:
1. Log create/edit/delete/activate/complete actions in AuditLog.
Testing:
- Each Dare API call generates an AuditLog entry with correct action and dareId.
```

---

### Milestone E: Prize CRUD

```text
# Prompt E1: Create & List Prizes
Context:
Prize model exists.
Task:
1. `POST /sessions/:id/prizes` → create Prize.
2. `GET /sessions/:id/prizes` → list all.
Testing:
- Create returns new Prize; list returns array.
```

```text
# Prompt E2: Edit & Delete Prize
Context:
List/create done.
Task:
1. `PUT /sessions/:id/prIZES/:prizeId` → update if not redeemed.
2. `DELETE /sessions/:id/prizes/:prizeId` → only if not redeemed.
Testing:
- Editing/deleting a redeemed prize returns 400.
```

```text
# Prompt E3: Redeem Prize Endpoint
Context:
Users spend points to redeem prizes.
Task:
1. `POST /sessions/:id/prizes/:prizeId/redeem`:
   - Check user’s points balance ≥ cost.
   - Deduct cost, mark redeemed_by (deviceId) and redeemed_at.
   - Emit Notification type `PRIZE_REDEEMED`.
Testing:
- Redeeming with sufficient points succeeds.
- Insufficient points returns 400.
```

```text
# Prompt E4: Role-Based Access for Prize
Context:
Darer configures prizes; Doer redeems.
Task:
1. Only Darer can create/edit/delete.
2. Only Doer can redeem.
Testing:
- 403 responses on role violation.
```

```text
# Prompt E5: Prize Audit Trails
Context:
AuditLog exists.
Task:
1. Log create/edit/delete/redeem actions for Prize.
Testing:
- Each action adds correct AuditLog entry.
```

---

### Milestone F: Points Logic

```text
# Prompt F1: Points Balance Endpoint
Context:
Points get awarded; need balance query.
Task:
1. `GET /sessions/:id/devices/:deviceId/points` → return sum of Points.amount.
Testing:
- Aggregation correct after multiple awardPoints calls.
```

```text
# Prompt F2: Points History Endpoint
Context:
Need audit of point changes.
Task:
1. `GET /sessions/:id/devices/:deviceId/points/history` → list Points records.
Testing:
- Returns chronological list with correct amounts.
```

```text
# Prompt F3: Enforce Non-Negative Balance
Context:
Rewards cost points.
Task:
1. In redeem endpoint, ensure balance never goes below zero.
2. Atomic transaction around deduct + record.
Testing:
- Concurrency test: two simultaneous redeem attempts cannot cause negative balance.
```

---

### Milestone G: Notification API

```text
# Prompt G1: Create & List Preferences
Context:
Users should toggle notifications.
Task:
1. Migration/model for `NotificationPreference` (deviceId, type, enabled).
2. `GET /sessions/:id/devices/:deviceId/notifications/preferences`.
3. `PUT .../preferences` to update.
Testing:
- Preferences persist and return correct state.
```

```text
# Prompt G2: List Notifications & Mark Read
Context:
Notification table exists.
Task:
1. `GET /sessions/:id/notifications` → list all for session.
2. `POST /sessions/:id/notifications/:notifId/read` → mark as read.
Testing:
- Read flag toggles; listing shows updated flag.
```

```text
# Prompt G3: Filtering by Preference
Context:
Notifications emitted on events.
Task:
1. On awardPoints or redeem, only create Notification if preference enabled for that device/type.
Testing:
- Disabled preference prevents Notification record.
```

```text
# Prompt G4: Notification Cleanup
Context:
Old notifications can clutter.
Task:
1. Scheduled job: delete notifications older than 30 days.
Testing:
- After seeding old notifications, cleanup removes them.
```

---

### Milestone H: Mobile App Scaffolding

```text
# Prompt H1: React Native Project Init
Context:
We chose React Native + TypeScript.
Task:
1. `npx react-native init DareApp --template react-native-template-typescript`.
2. Configure monorepo Yarn workspaces.
Testing:
- App builds and runs in simulator showing blank screen.
```

```text
# Prompt H2: Navigation Setup
Context:
We need role‐based flows.
Task:
1. Install React Navigation.
2. Define stack navigator with two flows: DarerStack, DoerStack.
Testing:
- Selecting a mock role on splash navigates to correct stack.
```

```text
# Prompt H3: Shared UI Components
Context:
We’ll reuse buttons, lists, inputs.
Task:
1. Create `components/Button`, `components/TextInput`, `components/Card`.
2. Add basic theming.
Testing:
- Render sample screen using these components.
```

---

### Milestone I: Pairing Flow UI

```text
# Prompt I1: QR Code Generation
Context:
Backend returns QR payload.
Task:
1. Install `react-native-qrcode-svg`.
2. On Darer flow, call `/sessions` + `/devices`, render QR code.
Testing:
- QR graphic visible for new session.
```

```text
# Prompt I2: QR Code Scanning
Context:
Doer needs to scan.
Task:
1. Install `react-native-camera` or `vision-camera`.
2. In Doer flow, open scanner, parse QR, POST to `/sessions/:id/devices`.
Testing:
- Scanning code adds device and navigates to home.
```

```text
# Prompt I3: Session Expiry Handling
Context:
Expired sessions return 404.
Task:
1. On scan error 404, show “Session expired” and retry option.
Testing:
- Simulate old session; scanning shows error screen.
```

---

### Milestone J: Dare UI & Sync

```text
# Prompt J1: List & Pull Dares
Context:
We have WS and REST.
Task:
1. On mount, fetch `/dares`, render list.
2. Subscribe to WS events to update list in real time.
Testing:
- Creating a dare in another client updates list automatically.
```

```text
# Prompt J2: Create Dare UI
Context:
Darer can propose new dare.
Task:
1. Form with TextInput + Submit triggers `POST /dares`.
2. Optimistic add to list, rollback on error.
Testing:
- Submitting adds new card; backend persist confirmed.
```

```text
# Prompt J3: State Controls UI
Context:
Darer toggles state.
Task:
1. On PROPOSED, show “Activate” button.
2. On ACTIVE, show “Complete” (only in Doer flow).
3. Call respective endpoints.
Testing:
- Buttons appear/disappear appropriately; state updates.
```

---

### Milestone K: Prize UI & Sync

```text
# Prompt K1: List & Pull Prizes
Context:
Same as Dares.
Task:
1. Fetch `/prizes`, WS subscribe.
2. Render cost and status.
Testing:
- List updates when backend changes.
```

```text
# Prompt K2: Create/Edit Prize UI
Context:
Darer only.
Task:
1. Form for description + cost.
2. Edit inline or modal.
Testing:
- Creating/editing updates list and persists.
```

```text
# Prompt K3: Redeem Prize UI
Context:
Doer only.
Task:
1. On tap, confirm redemption.
2. Call `/redeem`, show spinner and update status.
Testing:
- Redeemed state reflects in UI and cannot be tapped again.
```

---

### Milestone L: Points & Notifications UI

```text
# Prompt L1: Points Balance Display
Context:
Backend endpoint exists.
Task:
1. Fetch `/devices/:id/points` on home screen.
2. Show numeric balance with icon.
Testing:
- Balance updates after awardPoints event via WS.
```

```text
# Prompt L2: Notifications Center
Context:
API to list & mark read.
Task:
1. Notification tab showing unread badge count.
2. Tapping notification marks it read and navigates if relevant.
Testing:
- Unread count updates; mark‐read persists.
```

```text
# Prompt L3: Notification Preferences UI
Context:
Preferences endpoint exists.
Task:
1. Toggles for each notification type in Settings.
2. PUT to update.
Testing:
- Disabling type hides future notifications of that type.
```

---

### Milestone M: Error & Offline Handling

```text
# Prompt M1: Global Error Boundary
Context:
Network calls may fail.
Task:
1. Wrap app in error boundary.
2. Show friendly retry UI on uncaught errors.
Testing:
- Simulate JS error; boundary catches and shows fallback.
```

```text
# Prompt M2: Offline Caching & Retry
Context:
Users may lose connectivity.
Task:
1. Use React Query or Redux Toolkit Query with caching and retry.
2. Show offline banner when fetch fails.
Testing:
- Turn off network; app shows offline indicator and retries when restored.
```

---

### Milestone N: Push Notifications

```text
# Prompt N1: FCM/APNs Integration
Context:
Users expect push alerts.
Task:
1. Install and configure Firebase Cloud Messaging.
2. Register device tokens on backend.
Testing:
- Sending test push from Firebase console arrives on device.
```

```text
# Prompt N2: Respect Preferences
Context:
Users toggled prefs.
Task:
1. On server, filter push sends by NotificationPreference.
2. In mobile, respect foreground/background behavior.
Testing:
- Disabled type in prefs stops push delivery.
```

---

### Milestone O: End-to-End Testing

```text
# Prompt O1: Automated E2E Tests with Detox
Context:
We need full-flow tests.
Task:
1. Install Detox.
2. Write test: Darer creates session → Doer joins → Darer posts dare → Doer completes → prize redeemed.
Testing:
- All steps pass in CI emulator.
```

```text
# Prompt O2: Backend Integration Tests
Context:
Beyond unit, we need service-level.
Task:
1. Spin up test DB in CI.
2. Run integration tests covering session → dare → prize → points → notifications.
Testing:
- All integration tests pass in CI matrix.
```

---

### Milestone P: Release & Monitoring

```text
# Prompt P1: Staging & Production Deploy
Context:
Backend ready.
Task:
1. Dockerize backend, push to registry.
2. Configure Kubernetes or serverless deploy for staging/prod.
3. Add database migration hook.
Testing:
- Hitting staging URL runs all routes. Smoke tests pass.
```

```text
# Prompt P2: Monitoring, Analytics & Crash Reporting
Context:
We need observability.
Task:
1. Integrate Sentry (mobile + backend).
2. Add basic Prometheus metrics + Grafana dashboards for key endpoints.
3. Wire in Google Analytics / Firebase Analytics for user events.
Testing:
- Simulate error → Sentry capture.
- Hitting endpoints → metrics appear in Grafana.
```

---

Feed these prompts in order to your code-generation LLM to implement the Dare App with incremental, test-driven development. Happy coding!

