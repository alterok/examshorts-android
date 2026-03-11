package com.examshorts.app.data.repository

import com.examshorts.app.data.remote.dto.CategoryDto
import com.examshorts.app.data.remote.dto.CourseDto
import com.examshorts.app.data.remote.dto.QuestionDto
import com.examshorts.app.data.remote.dto.SubjectDto
import com.examshorts.app.data.remote.dto.TopicDto
import com.examshorts.app.data.remote.dto.UserDto
import com.examshorts.app.domain.model.Category
import com.examshorts.app.domain.model.Course
import com.examshorts.app.domain.model.Difficulty
import com.examshorts.app.domain.model.Question
import com.examshorts.app.domain.model.QuestionOption
import com.examshorts.app.domain.model.Subject
import com.examshorts.app.domain.model.Topic
import com.examshorts.app.domain.model.User

internal fun UserDto.toDomain(): User =
    User(
        userId = userId,
        name = name,
        email = email,
        role = role,
        pictureUrl = pictureUrl,
    )

internal fun CategoryDto.toDomain(): Category =
    Category(
        id = id,
        name = name,
        description = description,
        displayOrder = displayOrder,
    )

internal fun CourseDto.toDomain(): Course =
    Course(
        id = id,
        name = name,
        description = description,
        displayOrder = displayOrder,
    )

internal fun SubjectDto.toDomain(): Subject =
    Subject(
        id = id,
        name = name,
        description = description,
        displayOrder = displayOrder,
    )

internal fun TopicDto.toDomain(): Topic =
    Topic(
        id = id,
        name = name,
        description = description,
        displayOrder = displayOrder,
    )

internal fun QuestionDto.toDomain(): Question =
    Question(
        questionId = questionId,
        text = text,
        imageUrl = imageUrl,
        solvingTimeSec = solvingTime,
        difficulty = difficulty.toDifficulty(),
        explanation = explanation,
        options = options.map { QuestionOption(id = it.id, text = it.text, isCorrect = it.isCorrect) },
    )

private fun String.toDifficulty(): Difficulty =
    when (uppercase()) {
        "EASY" -> Difficulty.EASY
        "MEDIUM" -> Difficulty.MEDIUM
        "HARD" -> Difficulty.HARD
        else -> Difficulty.EASY
    }

