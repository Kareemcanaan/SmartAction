package com.smartaction.app.di

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.smartaction.app.data.cache.ResultCache
import com.smartaction.app.data.repository.InferenceRepositoryImpl
import com.smartaction.app.data.repository.ModelRepositoryImpl
import com.smartaction.app.domain.repository.InferenceRepository
import com.smartaction.app.domain.repository.ModelRepository
import com.smartaction.app.domain.usecase.CheckSensitiveDataUseCase
import com.smartaction.app.domain.usecase.ClassifyTextUseCase
import com.smartaction.app.presentation.main.MainViewModel
import com.smartaction.app.presentation.processtext.ProcessTextViewModel

class ViewModelFactory private constructor(
    private val context: Context
) : ViewModelProvider.Factory {

    private val modelRepository: ModelRepository by lazy {
        ModelRepositoryImpl(context)
    }

    private val inferenceRepository: InferenceRepository by lazy {
        InferenceRepositoryImpl(context, modelRepository)
    }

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

    companion object {
        @Volatile
        private var INSTANCE: ViewModelFactory? = null

        fun getInstance(context: Context): ViewModelFactory {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ViewModelFactory(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
