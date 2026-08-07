package com.examshorts.android.feature.catalog.data.mapper

import com.examshorts.android.core.database.entity.CategoryEntity
import com.examshorts.android.core.database.entity.CourseEntity
import com.examshorts.android.core.database.entity.SubjectEntity
import com.examshorts.android.core.database.entity.TopicEntity
import com.examshorts.android.core.model.Catalog
import com.examshorts.android.core.model.Category
import com.examshorts.android.core.model.Course
import com.examshorts.android.core.model.Subject
import com.examshorts.android.core.model.Topic
import com.examshorts.android.feature.filter.data.remote.dto.CatalogDto

internal fun CatalogDto.toCategoryEntities(): List<CategoryEntity> =
    categories.map {
        CategoryEntity(
            id = it.id,
            name = it.name,
            description = it.description,
            displayOrder = it.displayOrder,
        )
    }

internal fun CatalogDto.toCourseEntities(): List<CourseEntity> =
    courses.mapNotNull {
        val categoryId = it.categoryId ?: return@mapNotNull null
        CourseEntity(
            id = it.id,
            categoryId = categoryId,
            name = it.name,
            description = it.description,
            displayOrder = it.displayOrder,
        )
    }

internal fun CatalogDto.toSubjectEntities(): List<SubjectEntity> =
    subjects.mapNotNull {
        val courseId = it.courseId ?: return@mapNotNull null
        SubjectEntity(
            id = it.id,
            courseId = courseId,
            name = it.name,
            description = it.description,
            displayOrder = it.displayOrder,
        )
    }

internal fun CatalogDto.toTopicEntities(): List<TopicEntity> =
    topics.mapNotNull {
        val subjectId = it.subjectId ?: return@mapNotNull null
        TopicEntity(
            id = it.id,
            subjectId = subjectId,
            name = it.name,
            description = it.description,
            displayOrder = it.displayOrder,
        )
    }

internal fun toCatalogDomain(
    categories: List<CategoryEntity>,
    courses: List<CourseEntity>,
    subjects: List<SubjectEntity>,
    topics: List<TopicEntity>,
): Catalog {
    val topicModels = topics.map {
        Topic(
            id = it.id,
            subjectId = it.subjectId,
            name = it.name,
            description = it.description,
            displayOrder = it.displayOrder,
        )
    }

    val subjectModels = subjects.map {
        Subject(
            id = it.id,
            courseId = it.courseId,
            name = it.name,
            description = it.description,
            displayOrder = it.displayOrder,
            topics = topicModels.filter { topic -> topic.subjectId == it.id },
        )
    }

    val courseModels = courses.map {
        Course(
            id = it.id,
            categoryId = it.categoryId,
            name = it.name,
            description = it.description,
            displayOrder = it.displayOrder,
            subjects = subjectModels.filter { sub -> sub.courseId == it.id },
        )
    }

    return Catalog(
        categories = categories.map {
            Category(
                id = it.id,
                name = it.name,
                description = it.description,
                displayOrder = it.displayOrder,
                courses = courseModels.filter { course -> course.categoryId == it.id }
            )
        }
    )
}

internal fun TopicEntity.toDomain() = Topic(
    id = id,
    subjectId = subjectId,
    name = name,
    description = description,
    displayOrder = displayOrder
)
