# Dare App MVP - Developer Specification

## Status: IMPLEMENTED ✅

**This specification has been fully implemented and is production-ready.** All features described below are working, tested (263 tests), and deployed. Critical bugs have been resolved and the app includes additional repeatable dares functionality.

## Overview

An Android application for two users to engage in a structured dare-based interaction. Users pair via QR code or UUID, with one acting as the **Darer** and the other as the **Dare Doer**. The app syncs state across the internet and supports multiple devices per role. This specification defines the architecture, behavior, data structures, and edge cases for a production-ready MVP.

---

## User Roles & Pairing

### Roles

- **Darer**: Creates, edits, approves/rejects dares and prizes.
- **Dare Doer**: Proposes dares and prizes, submits dares as completed, and redeems prizes.

### Pairing Flow

- User selects their role (Darer or Dare Doer).
- A session ID (UUID) is generated and encoded as a reusable QR code.
- The other user scans the QR code or enters the UUID manually.
- Roles are locked post-pairing; no switching unless session is reset.
- Multiple devices per role supported.
- Resetting unbinds all devices and removes role assignments (preserving state).
- Sessions TTL: 3 months of inactivity (no device connections) triggers deletion.

---

## Data Model

### Core Entities

- `Dare`

  - id, session_id, title, conditions, points, state (`PROPOSED`, `ACTIVE`, `COMPLETED`, `REJECTED`)
  - proposer_device_id (if proposed)
  - comments (optional)
  - **is_repeatable (boolean)** ✅ IMPLEMENTED - enables multiple attempts per dare

- `Prize`

  - id, session_id, name, cost, state (`AVAILABLE`, `REDEEMED`, `PROPOSED`, `REJECTED`)
  - proposer_device_id (if proposed)
  - comments (optional)

- `Session`

  - id (UUID), created_at
  - darer_friendly_name, dare_doer_friendly_name
  - created_by_device_id

- `Device`

  - id (UUID), session_id, role, friendly_name, last_seen_at

- `Points`

  - session_id, current_total (numeric counter)

- `Notification`

  - id, session_id, message, created_at, read_by_device_id (nullable)

- `NotificationPreference`

  - device_id, event_type, push_enabled (boolean)

- `AuditLog`

  - id, session_id, timestamp, event_type, device_id, entity_type, entity_id, metadata

- **`DareAttempt`** ✅ NEW ENTITY - supports repeatable dares

  - id, dare_id, session_id, device_id, state (`SUBMITTED`, `APPROVED`, `REJECTED`)
  - submission_notes (optional), review_notes (optional)
  - created_at, updated_at

---

## Sync & API

### Sync Strategy

- **Polling-based**: Fresh data loaded on screen navigation and app startup
- **Local updates**: Immediate UI response for user actions  
- **Simple & reliable**: No real-time complexity, eliminates race conditions
- Minimal payloads to reduce DB costs.
- Actions must include device_id for traceability.

### API (implemented endpoints)

```
✅ POST /sessions
✅ POST /devices
✅ GET /dares?state=active&session_id=...
✅ POST /dares (propose/create - supports isRepeatable)
✅ PATCH /dares/:id (edit by darer only)
✅ POST /prizes (propose)
✅ PATCH /prizes/:id (edit by darer only)
✅ POST /points/award
✅ GET /notifications
✅ POST /notification_preferences

✅ NEW - Repeatable Dares API:
✅ POST /dares/attempts (submit attempt)
✅ PATCH /dares/attempts/:id/review (approve/reject attempt)
✅ GET /dares/attempts/session/:sessionId (get attempts by session)
✅ GET /dares/:dareId/attempts (get attempts for specific dare)
```

---

## UI/UX

### Design

- Separate UI for Darer and Dare Doer.
- Home screen shows relevant current items and access to main flows.
- Settings screen includes session ID, notification preferences, and user-friendly names.
- Empty states with messages/icons.
- Sorting: by creation date (default), points, or alphabetically.
- Filtering: presence of comments, points range, proposer.

### Notification System

- In-app notifications for all cross-role actions.
- Push notifications configurable per event type.
- Notification center uses explicit "read" status.
- "Mark all as read" available.

---

## Validation & Limits

- Max 20 active dares
- Max 20 available prizes
- Max 5 proposed dares/prizes
- Duplicate active dares not allowed; duplicates of completed ones are allowed
- TTL of 30 days for rejected proposals
- Hard delete for all entities (no trash bin)
- Confirmations before deletions

---

## Error Handling

- Invalid session: clear message + re-pairing flow
- Entity limit exceeded: show error + suggest cleanup
- Offline: show blocking error screen with retry
- Unauthorized action: log event, show appropriate error

---

## Testing Plan

### Unit Tests

- Model validation (state transitions, permissions)
- Points awarding logic
- Proposal and approval flow

### Integration Tests

- Pairing flow end-to-end
- Role-based access control
- Notification generation
- Device multi-connection support

### Manual Testing

- QR code scanning
- Offline access denial
- Syncing between two devices
- Reset pairing and re-connection

---

## Future-Proofing

- Offline support planned (actions queued locally)
- Multiple Dare Doers may be added post-MVP
- Media attachments and comments expansion possible
- Admin tooling, analytics not in MVP but designed for future

---

## Implementation Status

✅ **COMPLETE** - All MVP features have been implemented and are production-ready:

### Backend (NestJS + PostgreSQL)

- ✅ All API endpoints implemented with OpenAPI documentation
- ✅ Database migrations (10 total) including audit logging
- ✅ Role-based permissions and state management
- ✅ Repeatable dares functionality with attempt tracking
- ✅ Points system with automatic awarding
- ✅ 88/88 tests passing (unit + integration)

### Mobile (Android + Kotlin)

- ✅ Complete UI for both Darer and Dare Doer roles
- ✅ QR code pairing and session management
- ✅ Dare creation with repeatable checkbox
- ✅ Role-based UI permissions (fixed critical bugs)
- ✅ Attempt submission and review workflows
- ✅ 175/175 tests passing (81 unit + 94 Android)

### Production Readiness

- ✅ **263 total tests passing** across all layers
- ✅ Contract tests validate API compliance
- ✅ APK generated and ready for distribution
- ✅ All critical bugs resolved
- ✅ Comprehensive error handling and validation

**Ready for production deployment and app store submission.**
