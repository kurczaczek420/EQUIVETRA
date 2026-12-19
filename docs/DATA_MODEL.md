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

## Data rules
- Empty installation: zero user records.
- Required values are validated at save time.
- Use UUIDs, not list indexes or timestamps, as record identity.
- Preserve createdAt and updatedAt; record source and author for imported/shared data.
- Deletion and export must be explicit and user-accessible.
- Units and time zones must be stored consistently and displayed with locale-aware formatting.
