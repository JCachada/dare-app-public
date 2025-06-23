# Dare App MVP — TODO Checklist

## 0 · Project Kick-off
- [x] Create private Git repository (`android`, `backend`, `docs` folders)
- [x] Copy this `todo.md` into `/docs`
- [ ] Add licence + code-of-conduct
- [ ] Set up issue templates (bug / feature / chore)
- [x] Enable branch protection & PR reviews

## 1 · Dev Environment
- [ ] Pick **backend stack** (e.g. Kotlin + Ktor, Node + Express, or Firebase Functions)
- [ ] Pick **DB** (PostgreSQL / Supabase / Firestore)
- [ ] Install Android Studio Hedgehog 🐛
- [ ] Define shared environment variables schema (`.env.example`)
- [ ] Configure linting + formatting (KTlint / ESLint / Prettier)
- [ ] Set up CI (GitHub Actions) to run unit tests + Android lint on every PR

## 2 · Data Model & Database
- [ ] Translate spec entities into SQL / NoSQL schema  
    - [ ] `Session`
    - [ ] `Device`
    - [ ] `Dare`
    - [ ] `Prize`
    - [ ] `Points`
    - [ ] `Notification`
    - [ ] `NotificationPreference`
    - [ ] `AuditLog`
- [ ] Add indexes on `{session_id, state}`, `{device_id}`, TTL fields
- [ ] Write migrations / seed scripts
- [ ] Automate **3 month inactivity cleanup** job (cron or DB TTL)

## 3 · API Layer & Sync
- [ ] Design REST surface exactly as spec (CRUD + query params)
- [ ] Enforce role-based permissions middleware
- [ ] Require `device_id` on every mutating call
- [ ] Implement pagination + minimal/selective fields
- [ ] Handle optimistic concurrency (ETag or updated_at checks)
- [ ] Unit-test each endpoint, happy + failure paths
- [ ] Draft OpenAPI / Swagger docs

## 4 · Session & Pairing Flow
- [ ] **Darer** flow: create session ➜ show QR/UUID
- [ ] **Dare Doer** flow: scan/enter UUID ➜ POST `/devices`
- [ ] Lock roles after pairing
- [ ] Support multiple devices per role
- [ ] Implement **reset session** (keeps data, unbinds devices)
- [ ] Store `friendly_name` locally; patch to server

## 5 · Dares & Prizes
- [ ] Create dare **proposal** screen (Doer)
- [ ] Darer can **approve / reject / edit**
- [ ] Enforce max 20 active + max 5 proposed limits
- [ ] Duplicate detection on ACTIVE dares (title + conditions)
- [ ] Similar flow for prizes (including cost field)
- [ ] TTL auto-delete rejected proposals > 30 days

## 6 · Points System
- [ ] Endpoint `POST /points/award`
- [ ] Increment `current_total`
- [ ] Display running total on both apps
- [ ] Edge cases: negative points, large numbers

## 7 · Notifications
- [ ] Model creation in DB
- [ ] Generate notifications for every cross-role action
- [ ] Push toggle stored in `NotificationPreference`
- [ ] Implement in-app **Notification Center**  
    - [ ] Mark one as read  
    - [ ] Mark all as read
- [ ] Integrate FCM for push (Android)

## 8 · Android App (Shared Basics)
- [ ] Set up multi-module Gradle (core, ui-darer, ui-doer, data)
- [ ] Implement local cache + pull-on-open sync strategy
- [ ] Nice empty states (illustrations + messages)
- [ ] Global offline blocker with retry
- [ ] Error banners for validation / auth / limits
- [ ] Settings screen (session ID, names, push toggles)

### 8.1 Darer UI
- [ ] Home list: Proposed Dares, Active Dares, Proposed Prizes
- [ ] Approve/reject/edit dialogs
- [ ] Award points & mark dare as completed

### 8.2 Dare Doer UI
- [ ] Home list: Active Dares, Available Prizes, Points
- [ ] Submit dare as done
- [ ] Redeem prize (cost deduction)

## 9 · Validation & Limits
- [ ] Client-side checks mirror server limits
- [ ] Block creation when limits exceeded, show toast
- [ ] Confirm dialogs on delete / reset

## 10 · Testing Suite
### 10.1 Backend Unit Tests
- [ ] State-transition rules (Dare + Prize)
- [ ] Points awarding
- [ ] Permissions guard

### 10.2 Integration Tests
- [ ] Pairing end-to-end with two simulated devices
- [ ] Notification creation & read flow
- [ ] Multi-device sync for same role

### 10.3 Android Tests
- [ ] ViewModel unit tests
- [ ] Espresso UI tests (pairing, create dare, approve, complete)

### 10.4 Manual Test Checklist
- [ ] QR code scan on real phones
- [ ] Offline access denial & recovery
- [ ] Reset session and re-pairing

## 11 · CI/CD & Release
- [ ] Build, test, and upload backend Docker image
- [ ] Deploy to staging (Railway / Fly.io / AWS)
- [ ] Android CI builds → internal testing track
- [ ] Configure Play Store listing placeholders
- [ ] Set up crash + analytics SDK (Firebase Crashlytics)

## 12 · Monitoring & Logs
- [ ] Structured logging on backend
- [ ] Grafana / Datadog dashboards (API latency, error rate)
- [ ] Alert for 5xx spike

## 13 · Documentation
- [ ] Update `README` with architecture diagram
- [ ] CONTRIBUTING guide
- [ ] API reference (Swagger link)
- [ ] Postman collection / HTTPie examples

## 14 · Future-Proofing Stubs
- [ ] Placeholder tables / fields for media attachments
- [ ] Plan for multiple Dare Doers (role enum?)
- [ ] TODO comments for offline-first queue layer

---

*Happy daring!* 🚀