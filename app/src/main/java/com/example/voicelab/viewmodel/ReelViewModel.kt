package com.example.voicelab.viewmodel

import android.app.Application
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.voicelab.data.AudioRepository
import com.example.voicelab.data.SettingsManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File

data class ReelUiState(
    val script: String = "",
    val imageDescription: String = "",
    val googleFontCssUrl: String = "",
    val selectedMood: String = "Cinematic",
    val selectedVoice: String = "en-US-GuyNeural",
    val voices: List<String> = emptyList(),
    val isVoicesLoading: Boolean = false,
    val rate: String = "-10%",
    val pitch: String = "-5Hz",
    val isLoading: Boolean = false,
    val downloadStatus: String? = null,
    val error: String? = null,
    val generatedVideo: File? = null,
)

class ReelViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AudioRepository(application)
    private val settingsManager = SettingsManager(application)

    private val _uiState = mutableStateOf(ReelUiState())
    val uiState: State<ReelUiState> = _uiState

    fun onScriptChange(newScript: String) {
        _uiState.value = _uiState.value.copy(script = newScript)
    }

    fun onImageDescriptionChange(newDescription: String) {
        _uiState.value = _uiState.value.copy(imageDescription = newDescription)
    }

    fun onGoogleFontCssUrlChange(url: String) {
        _uiState.value = _uiState.value.copy(googleFontCssUrl = url)
    }

    fun onMoodChange(mood: String) {
        _uiState.value = _uiState.value.copy(selectedMood = mood)
    }

    fun onVoiceChange(voice: String) {
        _uiState.value = _uiState.value.copy(selectedVoice = voice)
    }

    fun onRateChange(newRate: String) {
        _uiState.value = _uiState.value.copy(rate = newRate)
    }

    fun onPitchChange(newPitch: String) {
        _uiState.value = _uiState.value.copy(pitch = newPitch)
    }

    fun refreshVoices() {
        viewModelScope.launch {
            val current = _uiState.value
            _uiState.value = current.copy(isVoicesLoading = true)

            val baseUrl = settingsManager.backendUrl.first()
            val apiKey = settingsManager.apiKey.first().ifBlank { null }
            val result = repository.listVoices(baseUrl, apiKey)

            result.onSuccess { voices ->
                val selected = _uiState.value.selectedVoice
                val nextSelected = if (selected.isBlank() || selected !in voices) {
                    voices.firstOrNull() ?: selected
                } else {
                    selected
                }
                _uiState.value = _uiState.value.copy(
                    isVoicesLoading = false,
                    voices = voices,
                    selectedVoice = nextSelected,
                )
            }.onFailure {
                _uiState.value = _uiState.value.copy(isVoicesLoading = false)
            }
        }
    }

    fun generateReel() {
        val currentState = _uiState.value
        if (currentState.script.isBlank()) {
            _uiState.value = currentState.copy(error = "Please enter a script")
            return
        }

        viewModelScope.launch {
            _uiState.value = currentState.copy(isLoading = true, error = null, generatedVideo = null)
            
            val baseUrl = settingsManager.backendUrl.first()
            val apiKey = settingsManager.apiKey.first().ifBlank { null }
            val result = repository.generateReel(
                baseUrl = baseUrl,
                apiKey = apiKey,
                script = currentState.script,
                mood = currentState.selectedMood,
                voice = currentState.selectedVoice,
                rate = currentState.rate,
                pitch = currentState.pitch,
                imageDescription = currentState.imageDescription.ifBlank { null },
                googleFontCssUrl = currentState.googleFontCssUrl.trim().ifBlank { null },
            )

            result.onSuccess { file ->
                _uiState.value = _uiState.value.copy(isLoading = false, generatedVideo = file)
            }.onFailure { exception ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false, 
                    error = "Failed to generate reel: ${exception.message}"
                )
            }
        }
    }

    fun downloadReel() {
        val file = _uiState.value.generatedVideo ?: return
        val result = repository.downloadFile(file, "video/mp4", "Reel")
        result.onSuccess { message ->
            _uiState.value = _uiState.value.copy(downloadStatus = message)
        }.onFailure { exception ->
            _uiState.value = _uiState.value.copy(error = "Download failed: ${exception.message}")
        }
    }

    fun clearDownloadStatus() {
        _uiState.value = _uiState.value.copy(downloadStatus = null)
    }
}
