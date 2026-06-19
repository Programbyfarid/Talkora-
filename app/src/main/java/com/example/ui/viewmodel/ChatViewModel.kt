package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ChatMessage
import com.example.data.model.ConversationTopic
import com.example.data.repository.ConversationRepository
import com.example.util.SpeechManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ConversationRepository()
    val speechManager = SpeechManager(application)

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private var currentTopic: ConversationTopic? = null
    var correctionLevel: String = "Beginner"
    var voiceSpeed: Float = 1.0f
    var voiceEnabled: Boolean = true

    fun startConversation(topic: ConversationTopic) {
        currentTopic = topic
        _messages.value = emptyList()
        fetchNextResponse() // Get initial greeting
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        
        val userMsg = ChatMessage(text = text, isFromUser = true)
        _messages.value = _messages.value + userMsg
        
        // Stop listening if sending typed msg
        speechManager.stopListening()
        
        fetchNextResponse()
    }

    fun retryLastMessage() {
        if (_messages.value.isNotEmpty() && _messages.value.last().isFromUser) {
           fetchNextResponse() 
        }
    }

    private fun fetchNextResponse() {
        val topic = currentTopic ?: return
        _isLoading.value = true
        
        viewModelScope.launch {
            val response = repository.getNextResponse(topic, _messages.value, correctionLevel)
            _messages.value = _messages.value + response
            _isLoading.value = false
            
            if (voiceEnabled && !response.hasError) {
                speechManager.speak(response.text, voiceSpeed)
            } else if (voiceEnabled && response.hasError) {
                // Read the corrected text
                response.correctedText?.let { speechManager.speak(it, voiceSpeed) }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        speechManager.destroy()
    }
}
