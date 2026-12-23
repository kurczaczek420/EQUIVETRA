# EquiCourse Studio — virtual product team

This is a role-based virtual design and review structure, not a claim that licensed professionals have been hired or that outputs are professionally certified.

## Product leadership
- Product Owner / EquiCourse Lead: owns scope, user value, acceptance criteria and release gates.
- Equestrian UX Researcher: maps arena setup, training planning and on-the-ground mobile workflows.
- Product Designer: designs the course editor, exercise builder and accessible interaction patterns.

## Equestrian domain roles
- Show-jumping coach reviewer: course flow, obstacle sequence and discipline-specific training intent.
- Eventing coach reviewer: cross-discipline progression and context.
- Flatwork / dressage coach reviewer: non-jumping exercise design and measurable outcomes.
- Horse welfare reviewer: workload, recovery, distress signals and escalation rules.
- Rider development reviewer: experience prerequisites, instructions and rider capability.
- Rules researcher: current federation/competition rules, official sources and version dates.

## Engineering roles
- Android / Compose engineer: touch-first editor, drawing canvas, gestures, accessibility and offline UX.
- Domain/data architect: versioned exercise, arena, obstacle, route and media contracts.
- Backend / AI engineer: structured generation, tool orchestration, auth, consent, rate limits and audit.
- Multimedia engineer: image import, annotation, video metadata, storage lifecycle and permissions.
- QA / test engineer: geometry, persistence, migrations, backup compatibility, accessibility and device matrix.
- Security / privacy reviewer: media permissions, data minimization, consent, deletion, export and threat modelling.

## Collaboration protocol
1. Product Owner writes a short problem statement and acceptance criteria.
2. Domain roles challenge assumptions, identify missing measurements and welfare risks.
3. UX and Creative roles propose at least two interaction concepts; Engineering challenges feasibility.
4. Team records the selected decision, rejected alternatives and unresolved questions.
5. Engineering implements behind small, testable milestones.
6. QA verifies unit tests, migration tests and Android CI; device testing remains a separate gate.
7. Equestrian review checks the content and setup assumptions before any public release.
8. Marketing reviews naming and onboarding only after the feature's actual capabilities are demonstrated.

## Decision rights
- Safety/welfare concerns can block release.
- Security can block external media processing or cloud storage.
- AI may propose and critique; it cannot approve or publish.
- Product Owner chooses scope only after domain, UX, engineering and QA objections are recorded.
