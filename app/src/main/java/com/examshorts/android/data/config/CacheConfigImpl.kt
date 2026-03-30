package com.examshorts.android.data.config

import com.examshorts.android.BuildConfig
import com.examshorts.android.domain.config.CacheConfig

class CacheConfigImpl : CacheConfig {
    override val catalogCacheInvalidationMillis: Long
        get() = BuildConfig.CACHE_INVALIDATION_MILLIS_CATALOG
    override val feedCacheInvalidationMillis: Long
        get() = BuildConfig.CACHE_INVALIDATION_MILLIS_FEED
}
