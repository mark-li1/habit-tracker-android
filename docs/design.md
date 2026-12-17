# HabitProof - Design

> **Status: draft.** This is a starting point for splitting the work into blocks, not a
> contract. Anything here may change as we build and learn; the [spec](spec.md) wins over
> this document. When the implementation diverges, update this file in the same change.
> Room and Postgres schemas may be reset freely until the first release; after that,
> migrations are append-only.

How the [spec](spec.md) is built. Terms are from the spec's Glossary.

## Architecture

```mermaid
flowchart LR
    subgraph App
        UI[Compose screens + ViewModels] --> D[Domain: Occurrence rules, Proof decision]
        RR[ReminderReceiver] --> D
        W[Glance widget] --> D
        D --> R[Repositories]
        R --> DB[(Room)]
        R --> API[API client]
        OB[Outbox worker] --> DB
        OB --> API
        PF[Proof pipeline: CameraX, ML Kit, Embedder] --> D
    end
    API -->|HTTPS + JSON| BE[Go backend]
    BE --> PG[(PostgreSQL)]
    BE -->|FCM HTTP v1| FCM[FCM] --> App
```

- Single `app` module, packages by layer: `ui`, `domain`, `data`, `proof`, `reminders`,
  `widget`. "No Android imports in `domain`" is held by review, not by the compiler.
- Hilt for DI, generated through KSP, never kapt: AGP 9's built-in Kotlin is incompatible with
  `kotlin-kapt`.
- Domain code has no Android dependencies and takes a `Clock`, so Occurrence rules are tested
  without a device.
- All ids are UUIDs generated on the client. Records created offline need no server round-trip,
  and a retried Outbox request is idempotent.

## Work blocks

```mermaid
flowchart LR
  S0[0. Skeleton and contracts] --> A[A. Domain rules]
  S0 --> B[B. Room and local repos]
  S0 --> C[C. Screens on fakes]
  S0 --> D[D. Proof pipeline]
  S0 --> E[E. Reminders]
  S0 --> F[F. Go backend]
  B --> G[G. Sync, auth, Friends, Feed, FCM, widget]
  F --> G
  A & B & C & D & E --> M1((M1: local-only app))
  G --> M2((M2: accounts and Friends))
  M2 --> H[H. Release build]
```

## Screens and navigation

```mermaid
flowchart LR
    Today --> Proof
    Today --> Editor[Habit editor]
    Editor --> Library
    Library --> Scan[Add Reference]
    Today --> History
    Today --> Feed
    Feed --> Friends
    Today --> Settings
    N[Reminder notification] --> Proof
    WG[Widget] --> Feed
```

- Proof is a deep link with the Occurrence id, so a notification opens it directly.
- Add Reference is reachable from the Library and from the Habit editor; on return the new
  Reference is preselected.

## MVVM

- One ViewModel per screen exposing a single `StateFlow<UiState>`; events go in as method calls.
- ViewModels read Room through `Flow`, so a sync or an Outbox write updates the screen without
  extra plumbing.
- Screen open → ViewModel calls `repository.refresh()`. On failure the state gets
  `offline = true` and keeps showing Room.
- The ReminderReceiver and the widget call the domain layer directly, never ViewModels.

## Local storage

```mermaid
erDiagram
    HABIT ||--o{ HABIT_REFERENCE : uses
    REFERENCE ||--o{ HABIT_REFERENCE : "used by"
    REFERENCE ||--|{ EMBEDDING : has
    HABIT ||--o{ OCCURRENCE : schedules
    OCCURRENCE ||--o| RESULT : ends_with
    HABIT {
        uuid id
        string title
        time windowStart
        time windowEnd
        int daysMask
        int deadlineMinutes
        string label "null in Reference mode"
        bool shared
    }
    REFERENCE {
        uuid id
        string name
        float threshold
        int embedderVersion
        bool needsRescan
        string thumbnailPath
    }
    EMBEDDING {
        uuid id
        blob vector
        int embedderVersion
        string cropPath
    }
    OCCURRENCE {
        uuid id
        instant windowStart
        instant windowEnd
        string state
    }
    RESULT {
        uuid occurrenceId
        string outcome
        instant at
        string seen "Reference name or label"
        float score
        string proofFramePath
    }
```

- Separate tables, not shown: `feed_item` (Friends' Results), `friend`, `friend_request`,
  `outbox` (autoincrement seq, type, JSON payload, attempts).
- A refresh upserts server data except rows whose id is in the Outbox.
- Images (Crops, Proof frames, thumbnails) are files in `filesDir`; Room keeps paths.
- DataStore: tokens (encrypted with a Keystore key), username, settings.

## External web API

Go: `net/http` router, `pgx` + `sqlc`, `goose` migrations. Stateless; any number of replicas.

| Endpoint | Purpose |
|---|---|
| `POST /auth/google`, `POST /auth/refresh` | Google ID token → access (15 min) + refresh token (rotated) |
| `PUT /me/username`, `PUT /me/fcm-token` | Profile |
| `GET /users/{username}` | Exact lookup |
| `POST /friend-requests`, `PATCH /friend-requests/{id}` | Send; accept, decline, cancel |
| `DELETE /friends/{id}`, `POST /blocks` | Remove, block |
| `GET /habits`, `PUT /habits/{id}`, `DELETE /habits/{id}` | Habits |
| `GET /references`, `PUT /references/{id}`, `DELETE /references/{id}` | Library with Embeddings |
| `PUT /references/{id}/thumbnail` | JPEG, size-limited |
| `PUT /results/{occurrenceId}` | Idempotent Result upload |
| `GET /feed?since=` | Friends' Results |

```mermaid
erDiagram
    USERS ||--o{ HABITS : owns
    USERS ||--o{ REFS : owns
    REFS ||--|{ EMBEDDINGS : has
    HABITS }o--o{ REFS : habit_refs
    HABITS ||--o{ RESULTS : produces
    USERS ||--o{ FRIENDSHIPS : "user_a < user_b"
    USERS ||--o{ FRIEND_REQUESTS : sends
    USERS ||--o{ BLOCKS : blocks
    USERS ||--o{ REFRESH_TOKENS : has
```

- `PUT` writes are upserts carrying the client's `updated_at`; the server stores the last
  received one.
- References are soft-deleted, so `PUT /habits` can reject a Habit that points to a deleted
  one.
- A Result of a shared Habit triggers FCM to each Friend's devices with only the Result id.
  The app then calls `GET /feed`.

## Proof pipeline

```mermaid
flowchart LR
    F[CameraX frame, keep latest] --> OD[Object Detection]
    OD -->|no object| X[reject]
    OD --> C[Crop]
    C -->|Reference| E[Embedder] --> S{any Reference: max cosine over its own Embeddings ≥ its threshold}
    C -->|Label| L{Image Labeling: mapped label ≥ confidence}
    S -->|yes| K
    L -->|yes| K{K consecutive hits}
    S -->|no| X
    L -->|no| X
    K -->|yes| OK[save Proof frame, Result → Room + Outbox]
```

- Threshold of a Reference = minimum leave-one-out similarity among its registration
  Embeddings, minus a margin.
- Embedder and Labeler sit behind interfaces with a version number; tests use fakes.

## Reminders

```mermaid
sequenceDiagram
    participant S as ReminderScheduler
    participant A as AlarmManager
    participant R as ReminderReceiver
    participant D as Domain
    S->>D: create next Occurrence of each Habit
    S->>A: start, deadline, end alarms
    A->>R: start / deadline
    R->>D: still OPEN?
    D-->>R: yes → notification
    A->>R: end
    R->>D: still OPEN?
    D-->>R: yes → close as MISSED, Result → Outbox
    D-->>R: no → leave unchanged
```

- PendingIntent request code = hash of Occurrence id + alarm kind, so re-arming replaces
  alarms instead of duplicating them.
- On app start, any OPEN Occurrence past its Window end is closed as MISSED.

## Security

The spec lists the rules; design specifics:
- Every backend query filters by the caller's user id from the token; Results are read with a
  join on `friendships` minus `blocks`.
- OkHttp `Authenticator` refreshes the access token once on 401, then signs the user out.
- `network_security_config` forbids cleartext; backup and device-transfer rules exclude `filesDir`
  images and Embeddings at file level. Store Embeddings in a separate database/file, not the main
  Room database, so other Room tables are not excluded with them.

## Automated tests

- App unit tests (JUnit, fake `Clock`, fake Embedder): Occurrence rules, Proof decision,
  ViewModels.
- Room tests (Robolectric, in-memory DB): Outbox order and refresh vs. unsent changes.
- Backend: `go test` with testcontainers-go Postgres, authorization per endpoint.

## Release build

- `release` build type: R8 + resource shrinking, keep rules for ML Kit, MediaPipe, Room and
  kotlinx.serialization.
- Signing config reads the keystore path and passwords from `local.properties` or environment
  variables; nothing in the repo.
- Backend URL per build type through `BuildConfig`.
