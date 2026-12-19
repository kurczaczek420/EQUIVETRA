# Local storage architecture

EQUIVETRA uses Room as the intended local persistence boundary.

- Database name: equivetra.db
- Current schema version: 1
- Tables: horses, rider_profiles, training_sessions
- Access: DAO -> repository implementation -> domain repository contract -> use case/ViewModel -> UI
- No pre-population callback, demo fixtures or sample profiles are configured.
- The database is created empty on first access.
- All entities use stable string IDs; timestamps are stored as epoch milliseconds and birth dates as ISO-8601.
- String lists use a JSON type converter.
- Destructive migrations are intentionally not enabled. Schema changes must introduce explicit Room migrations.
- Existing MVP SharedPreferences storage has not yet been migrated. The next integration step must migrate user-created local records safely before switching screens to Room.
- Backup, export and account sync require a separate security/privacy review before production.
