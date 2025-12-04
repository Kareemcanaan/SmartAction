package com.smartaction.app.presentation.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartaction.app.domain.repository.ModelRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(
    private val modelRepository: ModelRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<MainUiState>(MainUiState.Checking)
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        checkModelStatus()
    }

    private fun checkModelStatus() {
        viewModelScope.launch {
            val isDownloaded = modelRepository.isModelDownloaded()
            _uiState.value = if (isDownloaded) {
                MainUiState.Ready
            } else {
                MainUiState.NeedsDownload
            }
        }
    }

    fun downloadModel() {
        viewModelScope.launch {
            _uiState.value = MainUiState.Downloading(0)
            
            modelRepository.downloadModel { progress ->
                _uiState.value = MainUiState.Downloading(progress)
            }.onSuccess {
                _uiState.value = MainUiState.Ready
            }.onFailure { error ->
                _uiState.value = MainUiState.Error(
                    error.message ?: "Download failed"
                )
            }
        }
    }

    fun retryDownload() {
        downloadModel()
    }

    fun skipDownload() {
        _uiState.value = MainUiState.Skipped
    }
}

sealed class MainUiState {
    object Checking : MainUiState()
    object NeedsDownload : MainUiState()
    data class Downloading(val progress: Int) : MainUiState()
    object Ready : MainUiState()
    object Skipped : MainUiState()
    data class Error(val message: String) : MainUiState()
}
