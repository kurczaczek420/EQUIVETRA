# EQUIVETRA — Data model contracts

This document defines schemas, not pre-populated records. No demo or sample horse/rider records are shipped.

## Core entities

### RiderProfile
- id: UUID
- displayName: user-entered string
- experienceLevel: optional user-selected value
- goals: user-entered list
- createdAt / updatedAt: timestamps

### HorseProfile
- id: UUID
- name: required user-entered string
- breed: optional user-entered string
- birthDate: optional date
- sex: optional user-selected value
- heightCm: optional measurement
- colour: optional user-entered string
- notes: optional user-entered text
- createdAt / updatedAt: timestamps

### RiderHorsePair
- id: UUID
- riderId: reference to RiderProfile
- horseId: reference to HorseProfile
- relationshipStart: optional date
- goals: user-entered list
- status: active/inactive

The pair is a first-class relationship. A rider may work with multiple horses and a horse may have multiple authorized riders.

### TrainingSession
- id: UUID
- horseId and riderId: references
- occurredAt, duration, discipline and intensity
- user-entered objectives, notes and observations
- optional pairId

### HealthEvent, NutritionRecord, CareEvent
These are separate time-stamped records linked to a horse. They must not be collapsed into free-text training notes. Medication and health data require strict access controls and clear source attribution.

## EquiCourse Studio contracts (planned)

### ArenaSpec
- widthMeters / lengthMeters: positive metric dimensions entered by the user
- optional surface label and free-text setup notes

### ObstaclePlacement
- id: UUID; type: controlled obstacle category; label and notes
- xNormalized / yNormalized: position in the arena coordinate plane, each from 0.0 to 1.0
- rotationDegrees: orientation from 0 to 359
- optional widthCm / heightCm and optional media reference

### CourseRouteStep
- id, obstacleId, sequence; optional approach/direction and coaching note
- obstacleId must reference a placement in the same layout

### TrainingExercise
- id, title, discipline, difficulty, user-defined objectives and equipment list
- ordered ExercisePhase entries with instruction, duration, repetitions, rest and completion criteria
- coach notes and explicit review state

### CourseLayout and TrainingPlan
- A layout owns arena dimensions, obstacle placements, ordered route, optional exercise link and local media references.
- A training plan composes warm-up, exercises, breaks, cool-down and post-session reflection.
- Variants are separate revisions with stable IDs; editing one must not destroy the source layout.

### MediaAttachment
- metadata and app-managed local URI only; no binary payload in Room rows
- image/video kind, display name, capture/import date, optional description and consent state
- remote AI processing is disabled unless the user explicitly consents for that specific action.

## Data rules
- Empty installation: zero user records.
- Required values are validated at save time.
- Use UUIDs, not list indexes or timestamps, as record identity.
- Preserve createdAt and updatedAt; record source and author for imported/shared data.
- Deletion and export must be explicit and user-accessible.
- Units and time zones must be stored consistently and displayed with locale-aware formatting.
