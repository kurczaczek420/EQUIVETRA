# User data policy — implementation requirements

- Do not bundle fictional or pre-filled horse, rider, stable, training, health or feeding records.
- Only create a horse profile after an explicit user action in the APK.
- Show a genuinely empty state when the user has not created records.
- Explain which fields are required and which are optional.
- Ask for confirmation before destructive actions.
- Provide a path to export and permanently delete locally stored records.
- Do not upload personal or horse records without clear notice and consent.
- Keep secrets out of the Android package and public repository.
- Do not use user-entered data for model training by default.
- Before multi-user sharing or cloud sync, implement authentication, authorization, ownership checks and conflict handling.
