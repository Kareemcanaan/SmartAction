package com.smartaction.app

import com.smartaction.app.domain.model.ClassificationResult
import com.smartaction.app.domain.model.IntentCategory
import com.smartaction.app.domain.repository.InferenceRepository

/**
 * Fake implementation of InferenceRepository for testing
 * Returns immediate results without requiring the 1.5GB AI model
 */
class FakeInferenceRepository : InferenceRepository {

    private var initialized = true

    override suspend fun classifyText(text: String): Result<ClassificationResult> {
        // Simple rule-based classification for testing
        val category = when {
            text.contains("Paris", ignoreCase = true) -> IntentCategory.NAVIGATION
            text.contains("buy", ignoreCase = true) -> IntentCategory.SHOPPING
            text.contains("code", ignoreCase = true) -> IntentCategory.CODING
            else -> IntentCategory.GENERAL
        }

        val result = ClassificationResult(
            category = category,
            originalText = text,
            inferenceTimeMs = 10 // Fake fast inference
        )

        return Result.success(result)
    }

    override fun isInitialized(): Boolean = initialized

    override suspend fun initialize(): Result<Unit> {
        initialized = true
        return Result.success(Unit)
    }

    override fun release() {
        initialized = false
    }
}
