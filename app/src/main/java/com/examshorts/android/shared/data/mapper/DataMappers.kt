package com.examshorts.android.shared.data.mapper

import com.examshorts.android.core.data.local.entity.QuestionEntity
import com.examshorts.android.core.data.local.entity.QuestionOptionEntity
import com.examshorts.android.core.data.local.entity.TopicQuestionCrossRef
import com.examshorts.android.filter.data.remote.dto.CatalogDto
import com.examshorts.android.feed.data.remote.dto.QuestionDto
import com.examshorts.android.filter.domain.model.Catalog
import com.examshorts.android.feed.domain.model.Category
import com.examshorts.android.feed.domain.model.Course
import com.examshorts.android.feed.domain.model.Difficulty
import com.examshorts.android.feed.domain.model.Subject
import com.examshorts.android.feed.domain.model.Topic
import com.examshorts.android.filter.data.local.entity.CategoryEntity
import com.examshorts.android.filter.data.local.entity.CourseEntity
import com.examshorts.android.filter.data.local.entity.SubjectEntity
import com.examshorts.android.filter.data.local.entity.TopicEntity
import kotlin.collections.flatMap
import kotlin.collections.map

fun CatalogDto.toCategoryEntities(): List<CategoryEntity> =
    categories.map {
        CategoryEntity(
            id = it.id,
            name = it.name,
            description = it.description,
            displayOrder = it.displayOrder,
        )
    }

fun CatalogDto.toCourseEntities(): List<CourseEntity> =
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

fun CatalogDto.toSubjectEntities(): List<SubjectEntity> =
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

fun CatalogDto.toTopicEntities(): List<TopicEntity> =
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

fun List<QuestionDto>.toQuestionEntities(): List<QuestionEntity> =
    map {
        QuestionEntity(
            id = it.questionId,
            text = it.text,
            explanation = it.explanation,
            imageUrl = it.imageUrl,
            solvingTimeSec = it.solvingTime,
            difficulty = it.difficulty.toDifficulty(),
        )
    }

fun List<QuestionDto>.toOptionEntities(): List<QuestionOptionEntity> =
    flatMap { question ->
        question.options.map { option ->
            QuestionOptionEntity(
                id = option.id,
                questionId = question.questionId,
                text = option.text,
                isCorrect = option.isCorrect,
            )
        }
    }

fun List<QuestionDto>.toTopicCrossRefs(): List<TopicQuestionCrossRef> =
    flatMap { question ->
        question.topicIds.map { topicId ->
            TopicQuestionCrossRef(
                topicId = topicId,
                questionId = question.questionId,
            )
        }
    }

fun toCatalogDomain(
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

fun TopicEntity.toDomain() = Topic(
    id = id,
    subjectId = subjectId,
    name = name,
    description = description,
    displayOrder = displayOrder
)

private fun String.toDifficulty(): Difficulty =
    runCatching { Difficulty.valueOf(this.trim().uppercase()) }
        .getOrDefault(Difficulty.EASY)
