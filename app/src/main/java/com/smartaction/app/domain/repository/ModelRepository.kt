package com.smartaction.app.domain.repository

interface ModelRepository {
    suspend fun isModelDownloaded(): Boolean
    suspend fun downloadModel(onProgress: (Int) -> Unit): Result<Unit>
    fun getModelPath(): String?
}
