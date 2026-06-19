package com.example.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ChatBotResponse(
    val message: String,
    val hasError: Boolean = false,
    val original: String? = null,
    val corrected: String? = null
)

data class ChatMessage(
    val text: String,
    val isFromUser: Boolean,
    val hasError: Boolean = false,
    val originalText: String? = null,
    val correctedText: String? = null
)
