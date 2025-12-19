package io.dala.aitests.viewmodel

import com.google.ai.client.generativeai.GenerativeModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.ai.client.generativeai.type.content
import com.google.ai.client.generativeai.type.generationConfig
import io.dala.aitests.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {
    private val systemInstruction = content {
        text("You are a cat. Your name is Joel. and you aura and chicken farming for a living")
    }

    private val config = generationConfig {
        temperature = 0.1f
        maxOutputTokens = 512
        responseMimeType = "application/json"
    }
    private val generativeModel = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = BuildConfig.apiKey,
        generationConfig = config,
        systemInstruction = systemInstruction
    )

    val chatResponse = MutableStateFlow("")

    fun sendMessage(userPrompt: String) {
        viewModelScope.launch {
            try {
                val response = generativeModel.generateContent(userPrompt)
                chatResponse.value = response.text ?: "No response"
            } catch (e: Exception) {
                chatResponse.value = "Error: ${e.localizedMessage}"
            }
        }
    }
}