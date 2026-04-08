package com.examshorts.android.shared.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class Paged<T>(
    val content: List<T>,
    val empty: Boolean,
    val last: Boolean,
    val number: Int,
    val numberOfElements: Int,
    val pageable: Pageable,
    val size: Int,
    val totalElements: Int,
    val totalPages: Int
) {
    fun getElementIndexRange() = pageable.offset to (pageable.offset + numberOfElements - 1)
}
@Serializable
data class Pageable(
    val offset: Int,
    val pageNumber: Int,
    val pageSize: Int
)
