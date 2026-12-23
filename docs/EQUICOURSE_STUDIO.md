# EquiCourse Studio — product and engineering specification

## Vision
A mobile-first, offline-capable workshop for designing arena layouts, obstacle arrangements, exercises and complete training sessions. It serves riders and coaches who want to plan, visualize, explain, save, revise and review training without relying on a notebook or improvised sketch.

## Core workflows
1. Create a blank arena by entering its real dimensions and optional surface/setup notes.
2. Add obstacles from a configurable library and position them on a 2D plan.
3. Set rotation, label and optional dimensions; draw the route and number its sequence.
4. Annotate distances, approach lines, turns and coaching notes.
5. Save a layout as a draft or create a separate variant without overwriting the original.
6. Turn the layout into an exercise with goals, prerequisites, phases, repetitions, rest and completion criteria.
7. Compose a full training session from warm-up, one or more exercises, breaks and cool-down.
8. Attach local photos/documents and, in a later milestone, video with frame annotations.
9. Preview, print/export or share only after explicit user action and consent.
10. Record the actual session outcome and compare it with the plan.

## Main screens
- Studio Home: new layout, new exercise, training plan, saved drafts and recently edited items.
- Arena Setup: metric width/length, surface and orientation.
- Course Canvas: pan/zoom, grid, obstacle palette, drag/drop, rotate, duplicate, delete, undo/redo, route mode, measurement mode, labels and variants.
- Obstacle Inspector: type, label, orientation, optional dimensions, notes and attached media.
- Exercise Builder: goal, discipline, difficulty, prerequisites, equipment, ordered phases, repetitions, duration, rest, cues and stop criteria.
- Session Composer: warm-up, exercise blocks, breaks, cool-down and reflection.
- Media Board: local attachments, image annotation and future video review.
- Review & Safety: structural validation, unresolved inputs, welfare flags, coach checklist and approval state.
- Session Review: planned vs completed, user notes and optional media.

## Obstacle library
Initial categories: vertical, oxer, triple bar, wall, water jump, cavaletti, ground poles, cone and user-defined other. Library entries are symbols and metadata only; no standard dimensions are assumed. The user or qualified coach supplies actual setup dimensions.

## Spatial model
- Store arena width and length in metres.
- Store obstacle center positions as normalized coordinates in [0,1] for device-independent rendering.
- Store orientation in degrees.
- Convert distances between screen and arena units using arena dimensions and viewport transform.
- Never treat screen pixels as physical measurements.
- Route sequence references stable obstacle IDs, not list indexes.
- Use a separate immutable/revision-linked variant when branching a layout.

## Validation layers
A. Structural: required fields, unique IDs, valid coordinate range, route references, numeric bounds, media references.
B. Usability: unclear route, missing labels, no stated objective, missing setup details.
C. Welfare / coaching review: suitability for this horse/rider, workload, surface, progression, stopping conditions.
D. Rules: official rulebook and discipline-specific requirements, only where the exact scope and current source are known.
A clean structural result is not a safety certification. A warning must never be silently converted into approval.

## Multimedia roadmap
M1: local image/document attachment and preview.
M2: image annotation (arrows, labels, route overlay) stored as editable overlay data.
M3: video attachment with timestamps and coach notes.
M4: frame-by-frame review and side-by-side comparisons.
M5: computer vision only after data consent, validation dataset, bias review and expert evaluation.
No face/identity recognition is needed for the core use case.

## AI boundaries
AI creates editable drafts and explanations, not authoritative setup instructions. It must not invent dimensions, distances, capability levels, sources or regulations. It must state what is unknown and return NEEDS_CLARIFICATION when critical inputs are missing. Every AI-generated layout remains DRAFT until a human reviews it. AI cannot diagnose a horse or recommend continuing through pain or distress.

## Release milestones
- M0 Domain contracts and deterministic validator.
- M1 Room persistence, migrations, backup/export compatibility and blank-state tests.
- M2 Touch-first 2D canvas with manual obstacle placement and route drawing.
- M3 Exercise builder and training-session composer.
- M4 Local media attachments and annotation.
- M5 AI draft generation behind authenticated backend, consent and audit.
- M6 coach review workflow, rules research and controlled beta.
- M7 video analysis research, only after M1–M6 quality gates.

## Acceptance criteria for M0
- Domain types represent arena, obstacle placement, route, exercise phase, exercise, media attachment and review state.
- Validator catches out-of-bounds coordinates, duplicate obstacle IDs, invalid route references and invalid phase values.
- Warnings are separate from structural errors.
- No sample user records are created.
- Unit tests cover valid and invalid examples.
- Existing app CI remains green.


## Local persistence (schema v6)
Arena layouts are stored in the user's local Room database. Each layout stores metric dimensions and its obstacle collection as a typed JSON payload through a Room converter. Layout records are user-created only; the database does not preload sample arenas or obstacles. Schema migration 5→6 creates the new table and indexes without touching existing user tables. Local backup format databaseVersion 6 includes arena layouts; v4 and v5 backups remain importable and restore with an empty arena-layout table.
