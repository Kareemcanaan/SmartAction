package com.smartaction.app.domain.repository

import com.smartaction.app.domain.model.ClassificationResult

interface InferenceRepository {
    suspend fun classifyText(text: String): Result<ClassificationResult>
    fun isInitialized(): Boolean
    suspend fun initialize(): Result<Unit>
    fun release()
}
