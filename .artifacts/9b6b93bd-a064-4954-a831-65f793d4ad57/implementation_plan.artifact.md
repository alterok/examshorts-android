# Implementation Plan - Further Decoupling and Architecture Refinement

This plan aims to improve decoupling by moving feature-specific networking and database logic into their respective features, and extracting shared logic into headless features.

## Proposed Changes

### [Phase 1] Network Decoupling
Move feature-specific APIs and DTOs from `core.network` to their respective feature's `data/remote` layer.
- **[MOVE]** `core.network.auth.*` -> `feature.auth.data.remote.*`
- **[MOVE]** `core.network.feed.*` -> `feature.feed.data.remote.*`
- **[MOVE]** `core.network.filter.*` -> `feature.filter.data.remote.*`
- **[MOVE]** `core.network.remoteconfig.*` -> `feature.remoteconfig.data.remote.*`
- **[CLEANUP]** `core.network` will only contain common infrastructure (`Retrofit` provider, `ApiResponse`, `Paged`).

### [Phase 2] Data Mapper Refactoring
Split the global `DataMappers.kt` and move feature-specific mappers to their respective features.
- **[MOVE]** `toCategoryEntities`, `toCourseEntities`, etc. -> `feature.filter.data.mapper`
- **[MOVE]** `toQuestionEntities`, `toOptionEntities` -> `feature.feed.data.mapper`
- **[MOVE]** `TopicEntity.toDomain` -> `feature.catalog.data.mapper` (see Phase 4)

### [Phase 3] Database Consolidation
To ensure `core` does not depend on `feature`, move all Entities and DAOs to `core.database`.
- **[MOVE]** `feature.feed.data.local.dao.*` -> `core.database.dao.*`
- **[MOVE]** `feature.feed.data.local.entity.*` -> `core.database.entity.*`
- **[CLEANUP]** `AppDatabase` will now only import from `core.database`.

### [Phase 4] Headless Feature: `feature.catalog`
Extract shared metadata logic (Catalog and Filter state) into a headless feature to decouple `feed` from `filter` (the UI feature).
- **[NEW]** `com.examshorts.android.feature.catalog` (Headless: data, domain)
- **[MOVE]** `CatalogRepository`, `FilterRepository` -> `feature.catalog.data`
- **[MOVE]** `GetCatalogUseCase`, `ObserveFiltersUseCase`, `SaveFiltersUseCase`, `ResolveTopicIdsUseCase` -> `feature.catalog.domain`
- **[MOVE]** `FilterPreferencesDataStore` -> `feature.catalog.data.local`
- **[UPDATE]** `FeedViewModel` and `FilterViewModel` to depend on `feature.catalog` use cases.

### [Phase 5] Dependency Injection Cleanup
- Refactor `DataModule` and feature modules to reflect the new locations of DAOs, Repositories, and APIs.

## Dependency Rules (Strict)
1. `feature` -> `core` (Infrastructure)
2. `feature` -> `feature` (Headless only)
3. `core` MUST NOT depend on `feature`.
4. Feature `presentation` MUST NOT be depended on by other features.

## Verification Plan

### Automated Tests
- Run `./gradlew assembleDebug` after each major move.
- Fix broken imports iteratively.

### Manual Verification
- Verify app functionality (Feed, Filters, Update Dialog) remains intact.
