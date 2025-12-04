package com.smartaction.app.presentation.processtext

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartaction.app.data.cache.ResultCache
import com.smartaction.app.domain.model.ClassificationResult
import com.smartaction.app.domain.usecase.CheckSensitiveDataUseCase
import com.smartaction.app.domain.usecase.ClassifyTextUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class ProcessTextViewModel(
    private val classifyTextUseCase: ClassifyTextUseCase,
    private val checkSensitiveDataUseCase: CheckSensitiveDataUseCase,
    private val resultCache: ResultCache,
    private val modelRepository: com.smartaction.app.domain.repository.ModelRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ProcessTextUiState>(ProcessTextUiState.Idle)
    val uiState: StateFlow<ProcessTextUiState> = _uiState.asStateFlow()

    private var privacyCheckEnabled = true

    fun setPrivacyCheck(enabled: Boolean) {
        privacyCheckEnabled = enabled
    }

    fun isModelAvailable(): Boolean {
        return runBlocking {
            modelRepository.isModelDownloaded()
        }
    }

    fun processText(text: String) {
        if (text.isBlank()) {
            _uiState.value = ProcessTextUiState.Error("Empty text")
            return
        }

        // Privacy check
        if (privacyCheckEnabled && checkSensitiveDataUseCase(text)) {
            _uiState.value = ProcessTextUiState.SensitiveDataDetected
            return
        }

        // Check cache first
        resultCache.get(text)?.let {
            _uiState.value = ProcessTextUiState.Success(it, fromCache = true)
            return
        }

        viewModelScope.launch {
            _uiState.value = ProcessTextUiState.Loading
            
            classifyTextUseCase(text)
                .onSuccess { result ->
                    resultCache.put(text, result)
                    _uiState.value = ProcessTextUiState.Success(result, fromCache = false)
                }
                .onFailure { error ->
                    _uiState.value = ProcessTextUiState.Error(
                        error.message ?: "Classification failed"
                    )
                }
        }
    }
}

sealed class ProcessTextUiState {
    object Idle : ProcessTextUiState()
    object Loading : ProcessTextUiState()
    object SensitiveDataDetected : ProcessTextUiState()
    data class Success(
        val result: ClassificationResult,
        val fromCache: Boolean
    ) : ProcessTextUiState()
    data class Error(val message: String) : ProcessTextUiState()
}
