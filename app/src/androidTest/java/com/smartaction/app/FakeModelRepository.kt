package com.smartaction.app

import com.smartaction.app.domain.repository.ModelRepository

/**
 * Fake implementation of ModelRepository for testing
 * Simulates model being available without actual download
 */
class FakeModelRepository : ModelRepository {

    override suspend fun isModelDownloaded(): Boolean = true

    override suspend fun downloadModel(onProgress: (Int) -> Unit): Result<Unit> {
        return Result.success(Unit)
    }

    override fun getModelPath(): String = "/fake/model/path"
}
