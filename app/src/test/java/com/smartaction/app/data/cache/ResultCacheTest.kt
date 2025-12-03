package com.smartaction.app.data.cache

import com.smartaction.app.domain.model.ClassificationResult
import com.smartaction.app.domain.model.IntentCategory
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class ResultCacheTest {

    private lateinit var cache: ResultCache

    @Before
    fun setup() {
        cache = ResultCache()
    }

    @Test
    fun `stores and retrieves result`() {
        val text = "test text"
        val result = ClassificationResult(
            category = IntentCategory.GENERAL,
            originalText = text,
            inferenceTimeMs = 100
        )

        cache.put(text, result)
        val retrieved = cache.get(text)

        assertNotNull(retrieved)
        assertEquals(result.category, retrieved?.category)
        assertEquals(result.originalText, retrieved?.originalText)
    }

    @Test
    fun `returns null for non-existent key`() {
        val retrieved = cache.get("non-existent")
        assertNull(retrieved)
    }

    @Test
    fun `clears all entries`() {
        val result = ClassificationResult(
            category = IntentCategory.GENERAL,
            originalText = "test",
            inferenceTimeMs = 100
        )

        cache.put("key1", result)
        cache.put("key2", result)
        cache.clear()

        assertNull(cache.get("key1"))
        assertNull(cache.get("key2"))
    }

    @Test
    fun `overwrites existing key`() {
        val text = "test"
        val result1 = ClassificationResult(
            category = IntentCategory.GENERAL,
            originalText = text,
            inferenceTimeMs = 100
        )
        val result2 = ClassificationResult(
            category = IntentCategory.NAVIGATION,
            originalText = text,
            inferenceTimeMs = 200
        )

        cache.put(text, result1)
        cache.put(text, result2)

        val retrieved = cache.get(text)
        assertEquals(IntentCategory.NAVIGATION, retrieved?.category)
        assertEquals(200L, retrieved?.inferenceTimeMs)
    }
}
