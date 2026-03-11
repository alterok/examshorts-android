package com.examshorts.app.data.remote

import android.util.Log
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.examshorts.app.data.remote.api.FeedApi
import com.examshorts.app.data.repository.toDomain
import com.examshorts.app.domain.model.FeedFilters
import com.examshorts.app.domain.model.Question

class FeedPagingSource(
    private val feedApi: FeedApi,
    private val filters: FeedFilters,
) : PagingSource<Int, Question>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Question> {
        return runCatching {
            val page = params.key ?: 0
            val size = params.loadSize.coerceAtMost(30)
            val items = feedApi.getFeed(
                page = page,
                size = size,
                categoryId = filters.categoryId,
                courseId = filters.courseId,
                subjectId = filters.subjectId,
                topicId = filters.topicId,
            ).map { it.toDomain() }

            Log.i("FEED", "load: feed fetched items = ${items.size}")

            LoadResult.Page(
                data = items,
                prevKey = if (page == 0) null else page - 1,
                nextKey = if (items.isEmpty()) null else page + 1,
            )
        }.getOrElse { LoadResult.Error(it) }
    }

    override fun getRefreshKey(state: PagingState<Int, Question>): Int? {
        val anchorPosition = state.anchorPosition ?: return null
        val page = state.closestPageToPosition(anchorPosition) ?: return null
        return page.prevKey?.plus(1) ?: page.nextKey?.minus(1)
    }
}

