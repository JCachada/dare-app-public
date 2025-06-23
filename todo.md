# ✅ Dare App - TODO Checklist

This checklist tracks the full implementation of the Dare App MVP across all milestones (A–P), including setup, backend, mobile, testing, and release tasks.

---

## 📁 Milestone A: Repo & CI Setup

- [ ] A1: Initialize Git repo with `.gitignore`, README, and empty CI config
- [ ] A2: Create root `package.json` with Yarn workspaces for `backend` and `mobile`
- [ ] A2: Setup basic `package.json` in `backend` and `mobile` with `lint`, `test`, `start` scripts
- [ ] A3: Install ESLint in both workspaces with shared config (semicolon, 2-space indent)
- [ ] A3: Add `lint` job to CI to run on push
- [ ] A4: Install and configure Jest for both `backend` and `mobile`
- [ ] A4: Create sample sanity tests in each package
- [ ] A4: Add tests to CI workflow
- [ ] A5: Finalize `.github/workflows/ci.yml` with matrix jobs:
  - [ ] `lint-backend`
  - [ ] `lint-mobile`
  - [ ] `test-backend`
  - [ ] `test-mobile`

---

## 🗄️ Milestone B: DB & Models

- [ ] B1: Create migrations for `Session` and `Device` tables
- [ ] B1: Write test to create and read Session and Device
- [ ] B2: Define `Session` and `Device` ORM entities
- [ ] B2: Add service functions `createSession()` and `addDeviceToSession()`
- [ ] B2: Write unit tests for service functions
- [ ] B3: Implement TTL cleanup job (delete sessions inactive > 3 months)
- [ ] B3: Test cascade delete for Devices
- [ ] B4: Create migrations and models for `Dare` and `Prize`
- [ ] B4: Validate migration and ORM functionality
- [ ] B5: Write tests for valid and invalid Dare state transitions
- [ ] B6: Create `Points` and `Notification` migrations/models
- [ ] B6: Validate ORM operations on both
- [ ] B7: Implement `awardPoints` service:
  - [ ] Persist Points
  - [ ] Update `points_balance`
  - [ ] Emit Notification
- [ ] B7: Write unit tests for `awardPoints`
- [ ] B8: Create `AuditLog` migration and model
- [ ] B8: Add audit logging to key flows: session, dare, prize, points
- [ ] B8: Write tests that validate correct audit entries

---

## 🔗 Milestone C: Session Pairing API

- [ ] C1: Implement `POST /sessions` and `POST /sessions/:id/devices`
- [ ] C1: Return deviceId, QR payload
- [ ] C1: Write API tests
- [ ] C2: Implement `DELETE /sessions/:id/devices/:deviceId`
- [ ] C2: Implement `GET /sessions/:id/devices`
- [ ] C2: Test device removal and list filtering
- [ ] C3: Implement session TTL check (404 if expired)
- [ ] C3: Update `last_seen_at` on device access
- [ ] C4: Add WebSocket support at `/ws/:sessionId`
- [ ] C4: Broadcast CRUD events
- [ ] C4: Write WebSocket tests
- [ ] C5: Generate OpenAPI documentation for session/device endpoints
- [ ] C5: Validate with Swagger UI

---

## 🎯 Milestone D: Dare CRUD

- [ ] D1: Implement `POST /sessions/:id/dares` and `GET /sessions/:id/dares`
- [ ] D2: Add `PUT /sessions/:id/dares/:dareId` (only if PROPOSED)
- [ ] D2: Add `DELETE /sessions/:id/dares/:dareId` (only if PROPOSED)
- [ ] D3: Add `POST /.../activate` and `/complete` endpoints
- [ ] D4: Enforce role-based access (Darer vs Doer)
- [ ] D5: Log audit trail entries for each Dare action

---

## 🎁 Milestone E: Prize CRUD

- [ ] E1: Implement `POST /sessions/:id/prizes` and `GET /sessions/:id/prizes`
- [ ] E2: Implement `PUT` and `DELETE` (only if not redeemed)
- [ ] E3: Implement `POST /redeem` endpoint with balance check
- [ ] E3: Deduct points, update prize, emit Notification
- [ ] E4: Enforce role-based access (Darer configures, Doer redeems)
- [ ] E5: Add audit logs for create/edit/delete/redeem

---

## 🧮 Milestone F: Points Logic

- [ ] F1: Implement `GET /sessions/:id/devices/:deviceId/points` (balance)
- [ ] F2: Implement `GET /.../points/history`
- [ ] F3: Add transaction handling to prevent negative balances
- [ ] F3: Write concurrency tests for simultaneous redemptions

---

## 🔔 Milestone G: Notification API

- [ ] G1: Create `NotificationPreference` model and CRUD endpoints
- [ ] G2: Implement notification list + mark-as-read endpoints
- [ ] G3: Emit notifications only if preference is enabled
- [ ] G4: Scheduled job to clean up notifications older than 30 days

---

## 📱 Milestone H: Mobile App Scaffolding

- [ ] H1: Initialize React Native app with TypeScript template
- [ ] H1: Integrate with monorepo workspaces
- [ ] H2: Install and configure React Navigation
- [ ] H2: Create Darer and Doer stacks
- [ ] H3: Build shared UI components (Button, TextInput, Card)
- [ ] H3: Add theming support

---

## 🔗 Milestone I: Pairing Flow UI

- [ ] I1: Install `react-native-qrcode-svg`
- [ ] I1: Render QR from `/sessions` and `/devices` responses
- [ ] I2: Install scanner lib and implement Doer QR scan flow
- [ ] I2: Parse QR and POST to `/sessions/:id/devices`
- [ ] I3: Handle session expiration with user feedback

---

## 📃 Milestone J–L: Mobile UI + Sync

- [ ] J1: Dare list, create, activate/complete flow
- [ ] J1: Sync logic on screen open (pull)
- [ ] K1: Prize list, create/edit/redeem
- [ ] K1: Sync as with Dares
- [ ] L1: Points balance UI
- [ ] L2: Notification center, read toggle
- [ ] L2: Notification preferences UI

---

## 🧱 Milestone M: Error & Offline

- [ ] M1: Offline banner, retry logic, TTL handling
- [ ] M2: Graceful fallback screens for failed syncs

---

## 📲 Milestone N: Push Notifications

- [ ] N1: Integrate FCM/APNs
- [ ] N2: Emit push for relevant events
- [ ] N3: Respect notification preferences

---

## ✅ Milestone O: End-to-End Testing

- [ ] O1: Full scenario test: pair → propose dare → complete → redeem
- [ ] O2: Detox or emulator testing of full flow

---

## 🚀 Milestone P: Release

- [ ] P1: Backend deployment (staging)
- [ ] P2: Mobile build signed and uploaded (internal release)
- [ ] P3: CI/CD pipeline for deploy + release
- [ ] P4: Logging, crash reporting, analytics (Sentry, Firebase)

---