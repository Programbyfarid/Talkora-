package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.ProgressEntity
import com.example.data.repository.ProgressRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    val progressRepository = ProgressRepository(database.progressDao())

    val progress: StateFlow<ProgressEntity> = progressRepository.progressFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ProgressEntity()
        )

    init {
        viewModelScope.launch {
            progressRepository.initialize()
        }
    }

    fun updateCorrectionLevel(level: String) {
        viewModelScope.launch {
            progressRepository.updateProgress(progress.value.copy(correctionLevel = level))
        }
    }

    fun updateVoiceSpeed(speed: Float) {
        viewModelScope.launch {
            progressRepository.updateProgress(progress.value.copy(voiceSpeed = speed))
        }
    }

    fun toggleVoiceEnabled(enabled: Boolean) {
        viewModelScope.launch {
            progressRepository.updateProgress(progress.value.copy(voiceEnabled = enabled))
        }
    }
    
    fun resetProgress() {
        viewModelScope.launch {
            progressRepository.updateProgress(
                progress.value.copy(
                    currentLevel = 1,
                    practiceStreak = 0,
                    totalConversations = 0
                )
            )
        }
    }
}
