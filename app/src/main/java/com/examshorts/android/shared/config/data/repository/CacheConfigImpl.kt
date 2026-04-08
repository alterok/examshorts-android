package com.examshorts.android.shared.config.data.repository

import com.examshorts.android.BuildConfig
import com.examshorts.android.shared.config.domain.repository.CacheConfig

class CacheConfigImpl : CacheConfig {
    override val catalogCacheInvalidationMillis: Long
        get() = BuildConfig.CACHE_INVALIDATION_MILLIS_CATALOG
    override val feedCacheInvalidationMillis: Long
        get() = BuildConfig.CACHE_INVALIDATION_MILLIS_FEED
}
