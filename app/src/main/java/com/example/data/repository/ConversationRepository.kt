package com.example.data.repository

import com.example.BuildConfig
import com.example.data.model.ChatBotResponse
import com.example.data.model.ChatMessage
import com.example.data.model.ConversationTopic
import com.example.data.network.Content
import com.example.data.network.GeminiClient
import com.example.data.network.GenerateContentRequest
import com.example.data.network.Part
import com.squareup.moshi.Moshi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ConversationRepository {

    private val moshi = Moshi.Builder().build()
    private val jsonAdapter = moshi.adapter(ChatBotResponse::class.java)

    suspend fun getNextResponse(
        topic: ConversationTopic,
        history: List<ChatMessage>,
        correctionLevel: String
    ): ChatMessage = withContext(Dispatchers.IO) {
        
        val correctionPrompt = when(correctionLevel) {
            "Beginner" -> "Correct almost every noticeable grammar mistake."
            "Intermediate" -> "Correct only important grammar mistakes. Focus on flow."
            "Advanced" -> "Minimal corrections. Focus on conversational flow."
            else -> "Correct grammar mistakes."
        }

        val systemPromptStr = """
            ${topic.systemPrompt}
            $correctionPrompt
            
            IMPORTANT: You MUST respond ONLY with a valid JSON object. 
            Do NOT wrap the JSON in markdown blocks (no ```json). 
            Do NOT include any extra text or conversation outside of the JSON.
            
            JSON format:
            {
              "message": "Your conversational response",
              "hasError": true/false, // true if user made a grammar error in THEIR last message
              "original": "The user's original incorrect sentence", // only if hasError is true
              "corrected": "The corrected sentence" // only if hasError is true
            }
            
            Example if no error:
            {"message": "That's great! What did you do next?", "hasError": false}
            
            Example if there is an error:
            {"message": "Nice! You bought a dog.", "hasError": true, "original": "I buy a dog yesterday.", "corrected": "I bought a dog yesterday."}
        """.trimIndent()

        val contents = history.map { msg ->
            Content(
                role = if (msg.isFromUser) "user" else "model",
                parts = listOf(Part(text = msg.text))
            )
        }.toMutableList()

        if (contents.isEmpty()) {
            contents.add(Content(role = "user", parts = listOf(Part(text = "Hello, let's start the conversation."))))
        }

        if (BuildConfig.GEMINI_API_KEY.isBlank() || BuildConfig.GEMINI_API_KEY == "MY_GEMINI_API_KEY") {
            return@withContext ChatMessage("Please configure your Gemini API Key in the AI Studio Secrets panel.", false)
        }

        val request = GenerateContentRequest(
            contents = contents,
            systemInstruction = Content(parts = listOf(Part(text = systemPromptStr)))
        )

        try {
            val response = GeminiClient.service.generateContent(BuildConfig.GEMINI_API_KEY, request)
            var responseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
            
            // Clean up any markdown that models sometimes add despite instructions
            responseText = responseText.replace("```json", "").replace("```", "").trim()

            val botResponse = try {
                jsonAdapter.fromJson(responseText)
            } catch (e: Exception) {
                // Fallback if structured output fails
                ChatBotResponse(message = responseText, hasError = false)
            }

            botResponse?.let {
                ChatMessage(
                    text = it.message,
                    isFromUser = false,
                    hasError = it.hasError,
                    originalText = it.original,
                    correctedText = it.corrected
                )
            } ?: ChatMessage("Sorry, I didn't understand that.", false)
            
        } catch (e: retrofit2.HttpException) {
            e.printStackTrace()
            val errorBody = e.response()?.errorBody()?.string() ?: e.message()
            ChatMessage("Network error. Please make sure you have internet access. \n\nHttp Exception: $errorBody", false)
        } catch (e: Exception) {
            e.printStackTrace()
            ChatMessage("Network error. Please make sure you have internet access. \n\n${e.message}", false)
        }
    }
}
