# Feature module boundaries

Each feature is implemented as a self-contained package with:
- presentation: Compose screens, ViewModels and UI state;
- domain: feature-specific use cases only when they are not shared;
- data: feature-specific repository implementation and mappers.

Features must depend on domain contracts, not on another feature's database or UI implementation. Shared visual elements belong in core/designsystem. Feature packages are introduced incrementally while the existing MVP navigation is migrated.
