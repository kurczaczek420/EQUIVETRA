# EQUIVETRA — Architecture

## Product rule: users own their records
A fresh installation contains no fictional horses, riders, training sessions, health events, feeding plans or stable records. Users create their own records through the app. Models and schemas are allowed; preloaded personal records are not.

## Implemented Android foundation
- Kotlin and Jetpack Compose UI.
- Room local database with horse, rider, structured training-session, general activity-entry and care-record tables.
- Repository implementations and ViewModels for horse profiles, rider profile, journal, structured training and care history.
- One-time import of legacy horse, rider and activity records from SharedPreferences.
- Manual dependency container.

## Data flow
UI event -> ViewModel -> repository contract -> Room DAO. The UI does not issue SQL directly. Training records reference the selected horse and current rider profile by stable IDs.

## Product boundaries
Training sessions are distinct from general journal entries. A session stores date/time, duration, discipline, intensity, objectives and notes. The journal stores general observations and activity notes.

## EquiCourse Studio — planned architecture
- Domain-first, offline-capable course and exercise models; no preloaded user records.
- 2D arena geometry uses normalized coordinates (0.0–1.0) independent of screen size, with arena dimensions stored in metres for measurement conversion.
- Obstacles, route steps, exercise phases, training plans and media references are separate concepts; a course layout can be revised into named variants without overwriting the original.
- The editor renders vector geometry locally. Media files are referenced by app-managed content URIs and metadata; binary media is not embedded in Room rows.
- AI may propose structured drafts only. A deterministic local validator checks schema, references and geometric bounds; it does not certify that a course is safe or suitable.
- Approval is an explicit human action. AI cannot publish a draft as coach-approved or silently change an existing plan.
- Future persistence requires a Room migration and corresponding backup export/import format migration before release.

## Planned architecture
Feature-oriented boundaries for health records, nutrition, care, knowledge and pair intelligence. The care-history MVP stores user-entered events and optional due dates; it does not diagnose or prescribe treatment. Remote sync, authentication and AI orchestration require separate security and privacy design before implementation.

## AI and safety
No external AI model is connected in the current build. Future outputs must disclose sources, update dates and uncertainty. Health-related information must not be presented as a veterinary diagnosis or replacement for a veterinarian. Training recommendations must prioritize horse welfare and rider capability.

## Current limitations
Data is local to one device. There is no account, cloud sync, cloud backup or production backend integration. The app has not been verified on a physical Android device; CI compilation is not equivalent to device testing.
