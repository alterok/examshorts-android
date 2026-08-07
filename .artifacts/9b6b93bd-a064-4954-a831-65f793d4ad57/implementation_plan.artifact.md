# Implementation Plan - Restructure `:app` module to Pseudo-Modular Architecture

This plan aligns the `:app` module with the "Project Architecture & Implementation Guide" and the requested pseudo-modular structure.

## Proposed Package Structure

### `com.examshorts.android.core` (Infrastructure & Shared Logic)
- **`model`**: Common domain models.
- **`network`**: Retrofit services, DTOs, and API handling.
- **`database`**: Room Database, Entities, and DAOs.
- **`datastore`**: DataStore/Preferences logic.
- **`ui`**: Theme, common design system components, and adaptive utilities.
- **`navigation`**: Global navigation host and destinations.
- **`common`**: General utilities and extensions.

### `com.examshorts.android.feature.[feature_name]` (Business Features)
- **`domain`**: UseCases and Repository Interfaces.
- **`data`**: Repository implementations (interacts with `core.network` and `core.database`).
- **`presentation`**: ViewModels (UDF pattern) and UI Composables.
- **`navigation`**: Feature-specific navigation keys.

## Proposed Changes

### [Phase 1] Core Module Restructuring
#### [MOVE] `shared.domain.models` -> `core.model`
#### [MOVE] `shared.data.local.database` -> `core.database`
#### [MOVE] `shared.data.local.datastore` -> `core.datastore`
#### [MOVE] Feature-specific APIs/DTOs -> `core.network`
- e.g., `feature.auth.data.remote.api.AuthApi` -> `core.network.AuthApi`
#### [RENAME] `core.designsystem` -> `core.ui`
#### [RENAME] `core.utils` -> `core.common`

### [Phase 2] Feature Module Alignment
#### [REORGANIZE] `feature.feed`, `feature.filter`, `feature.auth`
- Ensure structure: `domain` (interfaces/usecases), `data` (repo impl), `presentation` (UI/VM).
- Move logic out of `shared` and into appropriate features or `core`.

### [Phase 3] UDF Migration (ViewModels)
#### [REFACTOR] ViewModels to use UDF Pattern
- Define `UiState`, `UiEvent`, and `Internal Actions`.
- Implement `reduce(Action)` function.
- ViewModels to refactor: `FeedViewModel`, `FilterViewModel`, `RemoteConfigViewModel`.

### [Phase 4] Final Cleanup
#### [DELETE] `com.examshorts.android.shared` package.
#### [UPDATE] All imports across the project.

## Dependency Rules
1. `feature` can depend on `core`.
2. `feature` can depend on other features' `domain` and `data` (if they are headless/shared).
3. `core` MUST NOT depend on `feature`.
4. `presentation` layer should strictly follow UDF.

## Verification Plan

### Automated Tests
- Run `./gradlew assembleDebug` after each major move.
- Fix broken imports iteratively.

### Manual Verification
- Verify the app launches and navigation between Feed and Filters works.
- Check that theme and UI components still render correctly after move to `core.ui`.
