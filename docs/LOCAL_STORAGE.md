# EQUIVETRA — local storage

## Current database
The Android app uses Room database `equivetra.db` (schema version 2), with no pre-populated rows or seed callbacks.

Tables:
- `horses` — profiles deliberately created by the user.
- `riders` — the locally stored rider profile.
- `training_sessions` — structured training records linked by horse and rider IDs.
- `activity_entries` — general journal notes, care and observations.

Training sessions and activity journal entries are separate concepts. A training session records a structured horse/rider pair, timestamp, optional duration, discipline, intensity, objectives and notes. The general journal is for broader notes and observations.

## Legacy import
On startup, one-time import routines copy existing horse profiles, activity entries and rider profile from the previous SharedPreferences storage into Room. Existing legacy values are retained in SharedPreferences; the import does not create an empty rider profile.

## Privacy and limitations
- Records remain on the device.
- No account system, cloud backup, cross-device synchronization or remote AI connection is implemented.
- Removing app data or uninstalling may remove locally stored records; users should not treat the MVP as a backup system.
- No horse or rider demo records are bundled.
