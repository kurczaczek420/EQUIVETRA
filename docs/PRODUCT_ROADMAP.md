# EQUIVETRA — Product Roadmap

## Product principle
Build a reliable horse-and-rider management product first. Add AI only where it can explain its inputs, cite current sources, expose uncertainty, and defer high-stakes decisions to qualified professionals.

## Stage 0 — Build reliability (current)
- [x] Android project skeleton and dark Compose UI
- [x] Local horse profiles, rider name, activity journal
- [x] FastAPI foundation
- [x] Android CI workflow
- [ ] Confirm first successful APK build
- [ ] Run app on a physical Android device and record defects
- [ ] Add automated backend tests

## Stage 1 — Useful stable-management MVP
- Structured horse profile: identity, age, breed, discipline, owner/rider relation
- Structured rider profile: experience, discipline, goals, limitations entered voluntarily
- Training log: discipline, duration, intensity, exercises, rider observations
- Health and care log: date, category, provider, notes, attachments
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

## Stage 6 — EquiCourse Studio (new priority)
- [ ] EquiKnowledge evidence catalog with source provenance and review lifecycle
- [ ] Versioned recommendation rules linked to verified sources
- [ ] Individual exercise matching across horse, rider, goals, health flags and environment
- [ ] Explainable recommendations with matched/missing factors and contraindication filters
- [ ] Offline-first 2D arena editor with metric dimensions and normalized obstacle coordinates
- [ ] Obstacle library with configurable type, dimensions, orientation, labels and notes
- [ ] Course route sequencing, approach direction, distance annotations and multiple layout variants
- [ ] Exercise builder: goals, phases, duration, repetitions, rest, equipment and coach notes
- [ ] Training-plan composer linking warm-up, exercises, breaks, cool-down and session reflection
- [ ] Local multimedia attachments with explicit per-item sharing consent
- [ ] Human review workflow and transparent validation warnings
- [ ] AI-assisted drafting with structured output, source tracking and deterministic validation
- [ ] Later: image annotation, video review, overlays and validated motion analysis

## Non-negotiable quality gates
- No fabricated sources, diagnoses, credentials or test results
- No AI-generated veterinary treatment instructions
- No recommendation to train through pain, lameness or acute distress
- Every consequential recommendation explains its basis and limitations
- Privacy, data export and deletion must be designed before cloud launch
