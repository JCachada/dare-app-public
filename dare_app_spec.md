# Dare App MVP - Developer Specification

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

  - id, session\_id, title, conditions, points, state (`PROPOSED`, `ACTIVE`, `COMPLETED`, `REJECTED`)
  - proposer\_device\_id (if proposed)
  - comments (optional)

- `Prize`

  - id, session\_id, name, cost, state (`AVAILABLE`, `REDEEMED`, `PROPOSED`, `REJECTED`)
  - proposer\_device\_id (if proposed)
  - comments (optional)

- `Session`

  - id (UUID), created\_at
  - darer\_friendly\_name, dare\_doer\_friendly\_name
  - created\_by\_device\_id

- `Device`

  - id (UUID), session\_id, role, friendly\_name, last\_seen\_at

- `Points`

  - session\_id, current\_total (numeric counter)

- `Notification`

  - id, session\_id, message, created\_at, read\_by\_device\_id (nullable)

- `NotificationPreference`

  - device\_id, event\_type, push\_enabled (boolean)

- `AuditLog`

  - id, session\_id, timestamp, event\_type, device\_id, entity\_type, entity\_id, metadata

---

## Sync & API

### Sync Strategy

- Real-time: Pull-based on screen open, using query params (e.g. `GET /dares?state=active&session_id=...`).
- Minimal payloads to reduce DB costs.
- Actions must include device\_id for traceability.

### API (minimal sample)

```
POST /sessions
POST /devices
GET /dares?state=active&session_id=...
POST /dares (propose)
PATCH /dares/:id (edit by darer only)
POST /prizes (propose)
PATCH /prizes/:id (edit by darer only)
POST /points/award
GET /notifications
POST /notification_preferences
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

## Conclusion

This document defines the initial MVP for the Dare App in full detail. The next step is implementation of backend endpoints, local storage scaffolding, and UI/UX according to these rules. Ask for modular exports or further breakdowns if needed.

