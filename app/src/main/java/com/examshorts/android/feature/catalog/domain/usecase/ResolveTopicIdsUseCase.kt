package com.examshorts.android.feature.catalog.domain.usecase

import com.examshorts.android.core.model.Catalog
import com.examshorts.android.core.model.FeedFilters
import com.examshorts.android.feature.catalog.domain.repository.CatalogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ResolveTopicIdsUseCase @Inject constructor(
    private val catalogRepository: CatalogRepository
) {

    operator fun invoke(
        selectedFilters: FeedFilters
    ): Flow<Set<Long>> {

        return catalogRepository.observeCatalog()
            .map { catalog ->
                resolveTopicIds(catalog, selectedFilters)
            }
    }

    fun resolveTopicIds(
        catalog: Catalog,
        selectedFilters: FeedFilters
    ): Set<Long> {

        val result = mutableSetOf<Long>()

        val selectedCategories = selectedFilters.categoryIds
        val selectedCourses = selectedFilters.courseIds
        val selectedSubjects = selectedFilters.subjectIds
        val selectedTopics = selectedFilters.topicIds

        result += selectedTopics
        return result
    }
}
