# Tasks - Restructure `:app` module

- [x] **Phase 1: Core Module Restructuring**
    - [x] Move `shared.domain.models` -> `core.model`
    - [x] Move `shared.data.local.database` -> `core.database`
    - [x] Move `shared.data.local.datastore` -> `core.datastore`
    - [x] Move `feature.auth` remote data (APIs/DTOs) -> `core.network`
    - [x] Rename `core.designsystem` -> `core.ui`
    - [x] Rename `core.utils` -> `core.common`
    - [x] Update imports for all moved files
- [x] **Phase 2: Feature Module Alignment**
    - [x] Move remaining `shared` logic into appropriate features or core
    - [x] Reorganize `feature.feed`, `feature.filter`, `feature.auth` into `domain`/`data`/`presentation`
- [x] **Phase 3: UDF Migration (ViewModels)**
    - [x] Refactor `FeedViewModel` to UDF
    - [x] Refactor `FilterViewModel` to UDF
    - [x] Refactor `RemoteConfigViewModel` to UDF
- [x] **Phase 4: Final Cleanup**
    - [x] Delete empty `shared` packages
    - [x] Final build verification and smoke test
