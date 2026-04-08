package com.examshorts.android.shared.domain.models

interface CacheConfig {
    val catalogCacheInvalidationMillis: Long
    val feedCacheInvalidationMillis: Long
}