package com.examshorts.android.core.model

interface CacheConfig {
    val catalogCacheInvalidationMillis: Long
    val feedCacheInvalidationMillis: Long
}