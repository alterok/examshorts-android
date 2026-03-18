package com.examshorts.android.domain.usecase

import com.examshorts.android.domain.model.Catalog
import com.examshorts.android.domain.model.FeedFilters
import com.examshorts.android.domain.repository.CatalogRepository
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

        val subjectsCoveredByTopics =
            catalog.topics
                .filter { it.id in selectedTopics }
                .map { it.subjectId }
                .toSet()

        val subjectsToExpand =
            selectedSubjects - subjectsCoveredByTopics

        result += catalog.topics
            .filter { it.subjectId in subjectsToExpand }
            .map { it.id }

        val subjectsCovered =
            subjectsCoveredByTopics + subjectsToExpand

        val coursesCovered =
            catalog.subjects
                .filter { it.id in subjectsCovered }
                .map { it.courseId }
                .toSet()

        val coursesToExpand =
            selectedCourses - coursesCovered

        val subjectsFromCourses =
            catalog.subjects
                .filter { it.courseId in coursesToExpand }
                .map { it.id }

        result += catalog.topics
            .filter { it.subjectId in subjectsFromCourses }
            .map { it.id }

        val allCoursesCovered = coursesCovered + coursesToExpand

        val categoriesCovered =
            catalog.courses
                .filter { it.id in allCoursesCovered }
                .map { it.categoryId }
                .toSet()

        val categoriesToExpand =
            selectedCategories - categoriesCovered

        val coursesFromCategories =
            catalog.courses
                .filter { it.categoryId in categoriesToExpand }
                .map { it.id }

        val subjectsFromCategories =
            catalog.subjects
                .filter { it.courseId in coursesFromCategories }
                .map { it.id }

        result += catalog.topics
            .filter { it.subjectId in subjectsFromCategories }
            .map { it.id }

        return result
    }
}