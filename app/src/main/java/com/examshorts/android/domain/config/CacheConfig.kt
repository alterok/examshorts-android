package com.examshorts.android.domain.config

interface CacheConfig {
    val catalogCacheInvalidationMillis: Long
    val feedCacheInvalidationMillis: Long
}