package com.examshorts.android.domain.usecase

import androidx.paging.PagingData
import androidx.paging.filter
import androidx.paging.map
import com.alterok.logutils.ktx.logI
import com.alterok.logutils.ktx.toLogI
import com.examshorts.android.domain.model.Question
import com.examshorts.android.domain.repository.FeedRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class GetFeedUseCase @Inject constructor(
    private val feedRepository: FeedRepository,
    private val catalogUseCase: GetCatalogUseCase,
    private val questionTopicTuplesUseCase: GetQuestionTopicTuplesUseCase
) {
    operator fun invoke(topicIds: List<Long>): Flow<PagingData<Question>> {
        return combine(
            catalogUseCase(),
            questionTopicTuplesUseCase(),
            feedRepository.observeFeed(topicIds)
        ) { catalog, qtMap, pagingData ->

            topicIds.toString().toLogI { "FeedUseCase" }

            val subjectMap = catalog.subjects.associateBy { it.id }
            val courseMap = catalog.courses.associateBy { it.id }
            val categoryMap = catalog.categories.associateBy { it.id }

            val topicToSubjectMap = catalog.topics.associate { it.id to it.subjectId }
            val subjectToCourseMap = catalog.subjects.associate { it.id to it.courseId }
            val courseToCategoryMap = catalog.courses.associate { it.id to it.categoryId }

            pagingData
                .filter { q ->
                val qTopics = qtMap[q.questionId] ?: emptyList()
                qTopics.any { it.id in topicIds }
            }.map { q ->

                val qTopics = qtMap[q.questionId] ?: emptyList()

                val primaryTopic = qTopics.firstOrNull()

                val subjectId = primaryTopic?.let { topicToSubjectMap[it.id] }
                val courseId = subjectId?.let { subjectToCourseMap[it] }
                val categoryId = courseId?.let { courseToCategoryMap[it] }

                val subject = subjectMap[subjectId]
                val course = courseMap[courseId]
                val category = categoryMap[categoryId]

                q.copy(
                    categoryName = category?.name,
                    courseName = course?.name,
                    subjectName = subject?.name,
                    topics = qTopics
                )
            }
        }
    }
}
