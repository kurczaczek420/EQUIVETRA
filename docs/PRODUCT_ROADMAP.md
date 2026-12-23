# EQUIVETRA — Product Roadmap

## Product principle
Build a reliable horse-and-rider management product first. Add AI only where it can explain its inputs, cite current sources, expose uncertainty, and defer high-stakes decisions to qualified professionals.

## Stage 0 — Build reliability
- [x] Android project skeleton and dark Compose UI
- [x] Local horse profiles, rider name, activity journal
- [x] FastAPI foundation
- [x] Android CI workflow and successful APK build in GitHub Actions
- [ ] Run app on a physical Android device and record defects
- [x] Automated backend and Android unit tests

## Stage 1 — Stable-management MVP
- Structured horse and rider profiles
- Training, health and care logs
- Medication and treatment reminders with user-entered schedules
- Calendar and notifications
- Export and delete user data
- Offline-first persistence with migration tests

## Stage 2 — Rider–Horse Intelligence
- Explicit horse/rider pairing records
- Shared training history and workload timeline
- Goal-to-capability matching and explainable suggestions
- Recovery and workload flags based on transparent rules
- Human review and feedback loop
- No diagnosis, treatment prescription, or unsafe training progression

## Stage 3 — Accounts and synchronization
- Authentication and account recovery
- Encrypted API transport and authorization
- Database migrations, backups, export and deletion
- Conflict resolution for offline edits
- Privacy policy and consent controls

## Stage 4 — AI assistant and trusted knowledge
- Retrieval from reviewed equestrian and veterinary sources
- Source URL, publisher, publication/update date and access date
- Confidence/uncertainty labels
- Prompt-injection-resistant source handling
- Separate informational, training and health pathways
- Human escalation for warning signs and clinical decisions

## Stage 5 — Advanced capabilities
- Video upload and analysis only after consent and privacy design
- Motion/biomechanics analysis validated against expert-labelled data
- Competition calendar and rules updates from official federations
- Nutrition support based on complete feed and forage data, with professional review

## Stage 6 — EquiCourse Studio
- [x] EquiKnowledge evidence catalog and source review lifecycle foundation
- [x] Versioned recommendation rules linked to source records
- [x] Deterministic relevance-ranking engine
- [x] Fail-closed health readiness gate for exercise suggestions
- [x] Domain models for metric 2D arena layouts and obstacles
- [x] Deterministic arena geometry validation
- [x] Persist arena layouts and obstacles locally in Room (schema v6; legacy backups remain restorable)
- [ ] Offline-first 2D canvas editor with drag, rotate, resize and snapping
- [ ] Obstacle library, route sequencing and distance annotations
- [ ] Exercise builder and training-plan composer
- [ ] Local multimedia attachments with explicit sharing consent
- [ ] Human review workflow and transparent validation warnings
- [ ] AI-assisted drafting with structured output, source tracking and deterministic validation
- [ ] Later: image annotation, video review, overlays and validated motion analysis

## Non-negotiable quality gates
- No fabricated sources, diagnoses, credentials or test results
- No AI-generated veterinary treatment instructions
- No recommendation to train through pain, lameness or acute distress
- Every consequential recommendation explains its basis and limitations
- Privacy, data export and deletion before cloud launch
- No user horse, rider, training, health or care records preloaded in the app
