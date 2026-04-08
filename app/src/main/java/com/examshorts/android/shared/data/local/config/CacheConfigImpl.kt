package com.examshorts.android.shared.data.local.config

import com.examshorts.android.BuildConfig
import com.examshorts.android.shared.domain.models.CacheConfig

class CacheConfigImpl : CacheConfig {
    override val catalogCacheInvalidationMillis: Long
        get() = BuildConfig.CACHE_INVALIDATION_MILLIS_CATALOG
    override val feedCacheInvalidationMillis: Long
        get() = BuildConfig.CACHE_INVALIDATION_MILLIS_FEED
}
