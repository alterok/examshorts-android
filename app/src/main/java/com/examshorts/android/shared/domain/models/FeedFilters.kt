package com.examshorts.android.shared.domain.models

data class FeedFilters(
    val categoryIds: Set<Long> = emptySet(),
    val courseIds: Set<Long> = emptySet(),
    val subjectIds: Set<Long> = emptySet(),
    val topicIds: Set<Long> = emptySet(),
) {
    fun hasAnySelection(): Boolean {
        return categoryIds.isNotEmpty() ||
                courseIds.isNotEmpty() ||
                subjectIds.isNotEmpty() ||
                topicIds.isNotEmpty()
    }


    companion object {
        val Empty = FeedFilters()
    }
}

fun FeedFilters.isEmpty() = this == FeedFilters.Empty
