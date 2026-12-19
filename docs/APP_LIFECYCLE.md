# Application lifecycle and dependency composition

- Android creates one EquiVetraApplication instance for the process.
- The application creates one AppContainer.
- AppContainer owns the Room-backed repositories and domain use cases.
- Feature ViewModels receive use cases through explicit factories.
- UI screens observe immutable StateFlow state and invoke ViewModel actions.
- The container is intentionally small and framework-light; Hilt is not required for this stage.
- No repository, database, or ViewModel creates sample user records.
- UI integration and SharedPreferences migration remain separate tasks and must be completed before claiming the screens use Room.
