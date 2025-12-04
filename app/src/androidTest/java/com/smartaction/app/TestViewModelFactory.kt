package com.smartaction.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.smartaction.app.data.cache.ResultCache
import com.smartaction.app.domain.repository.InferenceRepository
import com.smartaction.app.domain.repository.ModelRepository
import com.smartaction.app.domain.usecase.CheckSensitiveDataUseCase
import com.smartaction.app.domain.usecase.ClassifyTextUseCase
import com.smartaction.app.presentation.main.MainViewModel
import com.smartaction.app.presentation.processtext.ProcessTextViewModel

/**
 * Test ViewModelFactory that uses fake repositories
 * Allows testing without the 1.5GB AI model
 */
class TestViewModelFactory(
    private val inferenceRepository: InferenceRepository = FakeInferenceRepository(),
    private val modelRepository: ModelRepository = FakeModelRepository()
) : ViewModelProvider.Factory {

    private val classifyTextUseCase: ClassifyTextUseCase by lazy {
        ClassifyTextUseCase(inferenceRepository)
    }

    private val checkSensitiveDataUseCase: CheckSensitiveDataUseCase by lazy {
        CheckSensitiveDataUseCase()
    }

    private val resultCache: ResultCache by lazy {
        ResultCache()
    }

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(MainViewModel::class.java) -> {
                MainViewModel(modelRepository) as T
            }
            modelClass.isAssignableFrom(ProcessTextViewModel::class.java) -> {
                ProcessTextViewModel(
                    classifyTextUseCase,
                    checkSensitiveDataUseCase,
                    resultCache,
                    modelRepository
                ) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
