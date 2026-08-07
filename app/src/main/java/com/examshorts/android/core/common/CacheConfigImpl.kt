package com.examshorts.android.core.common

import com.examshorts.android.BuildConfig
import com.examshorts.android.core.model.CacheConfig

class CacheConfigImpl : CacheConfig {
    override val catalogCacheInvalidationMillis: Long
        get() = BuildConfig.CACHE_INVALIDATION_MILLIS_CATALOG
    override val feedCacheInvalidationMillis: Long
        get() = BuildConfig.CACHE_INVALIDATION_MILLIS_FEED
}
