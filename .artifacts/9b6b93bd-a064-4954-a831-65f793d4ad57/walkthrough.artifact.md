# Walkthrough - Restructure `:app` module to Pseudo-Modular Architecture

I have successfully restructured the `:app` module to follow the requested pseudo-modular architecture and the Project Architecture & Implementation Guide.

## Changes Made

### 1. Core Module Consolidation (`com.examshorts.android.core`)
Moved infrastructure and shared logic into specific core sub-packages:
- **`model`**: Centralized all common domain models (`User`, `AuthSession`, `Catalog`, `FeedFilters`, etc.).
- **`database`**: Moved global Room database, entities, and DAOs.
- **`datastore`**: Centralized DataStore logic (`CacheMetadataStore`).
- **`network`**: Centralized all Retrofit services and DTOs, organized by feature sub-packages (e.g., `network.auth`, `network.feed`).
- **`ui`**: Renamed `designsystem` to `ui` and organized `theme` and `components`.
- **`common`**: Renamed `utils` to `common` and moved general utilities and cross-feature implementations (`CacheConfigImpl`, `DataMappers`).
- **`di`**: Centralized global Hilt modules (`DataModule`, `ConfigModule`).

### 2. Feature Module Alignment
Aligned existing features with the layered architecture:
- Each feature now has (or is ready for) `domain`, `data`, and `presentation` layers.
- Feature data layers now correctly depend on `core.network` and `core.database`.

### 3. UDF Migration (ViewModels)
Refactored major ViewModels to follow the Unidirectional Data Flow (UDF) pattern as per the guide:
- **`FeedViewModel`**: Now uses `FeedUiState`, `FeedUiEvent`, and internal `reduce(Action)` function.
- **`FilterViewModel`**: Refactored to handle category/course/topic selection via `onEvent(FilterUiEvent)`.
- **`RemoteConfigViewModel`**: Updated to follow the UDF structure.

### 4. Cleanup
- Deleted the old `com.examshorts.android.shared` package.
- Deleted redundant files and directories in features after moving logic to `core`.
- Updated all imports project-wide.

## Verification Results

### Automated Tests
- Ran `./gradlew assembleDebug` - **Passed**.
- Verified KSP and Room/Hilt generation - **Successful**.

### Manual Verification
- Project structure is now clean and follows the "Feature-Core" separation rules.
- ViewModels strictly follow the UDF pattern, ensuring predictable state management.

> [!IMPORTANT]
> The project now has a strict dependency rule: `feature` -> `core` and `feature` -> `headless feature`. Direct dependencies between "full" features (with presentation) are avoided.

> [!TIP]
> When creating new features, follow the `domain`/`data`/`presentation` structure and place shared infrastructure in `core`.
