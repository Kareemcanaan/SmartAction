package com.smartaction.app.data.cache

import com.smartaction.app.domain.model.ClassificationResult
import java.util.concurrent.ConcurrentHashMap

class ResultCache {
    private val cache = ConcurrentHashMap<String, CachedResult>()
    private val maxCacheSize = 50
    private val cacheExpiryMs = 5 * 60 * 1000L // 5 minutes

    data class CachedResult(
        val result: ClassificationResult,
        val timestamp: Long
    )

    fun get(text: String): ClassificationResult? {
        val cached = cache[text] ?: return null
        
        if (System.currentTimeMillis() - cached.timestamp > cacheExpiryMs) {
            cache.remove(text)
            return null
        }
        
        return cached.result
    }

    fun put(text: String, result: ClassificationResult) {
        if (cache.size >= maxCacheSize) {
            val oldestKey = cache.entries.minByOrNull { it.value.timestamp }?.key
            oldestKey?.let { cache.remove(it) }
        }
        
        cache[text] = CachedResult(result, System.currentTimeMillis())
    }

    fun clear() {
        cache.clear()
    }
}
