package com.smartaction.app.domain.usecase

import com.smartaction.app.domain.model.ClassificationResult
import com.smartaction.app.domain.repository.InferenceRepository

class ClassifyTextUseCase(
    private val inferenceRepository: InferenceRepository
) {
    suspend operator fun invoke(text: String): Result<ClassificationResult> {
        if (!inferenceRepository.isInitialized()) {
            inferenceRepository.initialize().getOrElse {
                return Result.failure(it)
            }
        }
        return inferenceRepository.classifyText(text)
    }
}
