# EQUIVETRA — Architecture

## Product rule: users own their records
EQUIVETRA must never ship with fictional horses, riders, training sessions, health events, feeding plans or stable records. A new installation starts empty. A person using the APK creates their own rider profile and adds each horse through the app's forms. The application stores only records explicitly entered or imported by that user.

## Target architecture
The Android client follows feature-oriented Clean Architecture:

- **app** — application startup, navigation host, dependency composition.
- **core** — design system, common UI, errors, date/time, security and platform adapters.
- **domain** — business models, repository contracts and use cases; no Android or network dependencies.
- **data** — repository implementations, local database, remote API clients, mappers and synchronization.
- **feature/** — independent user-facing areas. Each feature owns its screens and presentation state.

Initial feature boundaries:
- dashboard
- rider-profile
- horses
- training
- health-records
- nutrition
- care
- knowledge
- pair-intelligence
- settings

A feature must not read another feature's storage directly. It uses domain contracts or application-level use cases.

## Data flow
UI event -> ViewModel/state holder -> use case -> repository interface -> local/remote data source.
Results return as explicit loading, success, empty and error states. UI does not construct SQL, JSON persistence or HTTP requests.

## Persistence and sync strategy
1. Local-first storage for the first usable release.
2. A versioned local database and migrations before expanding user data.
3. Explicit export, account deletion and recovery design before cloud sync.
4. Remote sync is opt-in and must handle conflicts, offline edits and retries.
5. API credentials and AI provider secrets remain server-side, never in the APK.

## Horse onboarding
The database starts empty. The user chooses **Konie -> Dodaj konia**, enters details, reviews them and saves. No built-in horse examples or automatic profiles. Horse records have stable IDs and timestamps; deleting a horse must follow a documented policy for linked records and user confirmation.

## Backend boundaries
FastAPI exposes versioned contracts and orchestrates authorized services. It must not invent or seed user data. Future endpoints require authentication, ownership checks, validation, rate limits and audit events before handling personal records.

## AI boundary
AI receives only the minimum user-authorized context. Outputs include purpose, limitations and provenance. Health-related outputs are informational and cannot claim a diagnosis or replace a veterinarian. Training recommendations must respect horse welfare and rider capability.

## Current implementation status
The existing Compose UI still contains an MVP persistence adapter based on SharedPreferences. The domain contracts added in this change establish the migration target; the UI has not yet been migrated to a database. Backend AI, accounts, remote sync and production authentication are not implemented.
