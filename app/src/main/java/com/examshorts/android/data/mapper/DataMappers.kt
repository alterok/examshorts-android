package com.examshorts.android.data.mapper

import com.examshorts.android.data.local.entity.CategoryEntity
import com.examshorts.android.data.local.entity.CourseEntity
import com.examshorts.android.data.local.entity.FeedEntity
import com.examshorts.android.data.local.entity.QuestionEntity
import com.examshorts.android.data.local.entity.QuestionOptionEntity
import com.examshorts.android.data.local.entity.QuestionWithOptions
import com.examshorts.android.data.local.entity.SubjectEntity
import com.examshorts.android.data.local.entity.TopicEntity
import com.examshorts.android.data.local.entity.TopicQuestionCrossRef
import com.examshorts.android.data.remote.dto.CatalogDto
import com.examshorts.android.data.remote.dto.QuestionDto
import com.examshorts.android.domain.model.Catalog
import com.examshorts.android.domain.model.Category
import com.examshorts.android.domain.model.Course
import com.examshorts.android.domain.model.Difficulty
import com.examshorts.android.domain.model.Question
import com.examshorts.android.domain.model.QuestionOption
import com.examshorts.android.domain.model.Subject
import com.examshorts.android.domain.model.Topic
import kotlin.random.Random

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

fun List<QuestionDto>.toFeedEntities(): List<FeedEntity> =
    mapIndexed { index, item ->
        FeedEntity(
            questionId = item.questionId,
            position = index,
            randomPosition = index
        )
    }

fun List<QuestionDto>.toTopicCrossRefs(): List<TopicQuestionCrossRef> =
    flatMap { question ->
        question.topicIds.distinct().map { topicId ->
            TopicQuestionCrossRef(
                topicId = topicId,
                questionId = question.questionId,
            )
        }
    }

fun List<QuestionWithOptions>.toDomainQuestions(): List<Question> =
    map { item ->
        Question(
            questionId = item.question.id,
            text = item.question.text,
            imageUrl = item.question.imageUrl,
            solvingTimeSec = item.question.solvingTimeSec,
            difficulty = item.question.difficulty,
            explanation = item.question.explanation,
            options = item.options.map {
                QuestionOption(
                    id = it.id,
                    text = it.text,
                    isCorrect = it.isCorrect,
                )
            },
        )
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

private fun String.toDifficulty(): Difficulty =
    runCatching { Difficulty.valueOf(this.trim().uppercase()) }
        .getOrDefault(Difficulty.EASY)
