package com.examshorts.android.shared.config.domain.repository

interface CacheConfig {
    val catalogCacheInvalidationMillis: Long
    val feedCacheInvalidationMillis: Long
}