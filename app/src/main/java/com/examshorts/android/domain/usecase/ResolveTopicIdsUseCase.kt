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

        val selectedCategories = selectedFilters.categoryIds ?: emptySet()
        val selectedCourses = selectedFilters.courseIds ?: emptySet()
        val selectedSubjects = selectedFilters.subjectIds ?: emptySet()
        val selectedTopics = selectedFilters.topicIds ?: emptySet()

        // 1️⃣ Direct topics
        result += selectedTopics

        // Subjects that already have topic selections
        val subjectsCoveredByTopics =
            catalog.topics
                .filter { it.id in selectedTopics }
                .map { it.subjectId }
                .toSet()

        // 2️⃣ Subjects → Topics
        val subjectsToExpand =
            selectedSubjects - subjectsCoveredByTopics

        result += catalog.topics
            .filter { it.subjectId in subjectsToExpand }
            .map { it.id }

        // Subjects covered by subject selection
        val subjectsCovered =
            subjectsCoveredByTopics + subjectsToExpand

        // Courses already covered by subjects
        val coursesCovered =
            catalog.subjects
                .filter { it.id in subjectsCovered }
                .map { it.courseId }
                .toSet()

        // 3️⃣ Courses → Subjects → Topics
        val coursesToExpand =
            selectedCourses - coursesCovered

        val subjectsFromCourses =
            catalog.subjects
                .filter { it.courseId in coursesToExpand }
                .map { it.id }

        result += catalog.topics
            .filter { it.subjectId in subjectsFromCourses }
            .map { it.id }

        // Courses covered
        val allCoursesCovered = coursesCovered + coursesToExpand

        // Categories already covered
        val categoriesCovered =
            catalog.courses
                .filter { it.id in allCoursesCovered }
                .map { it.categoryId }
                .toSet()

        // 4️⃣ Categories → Courses → Subjects → Topics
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