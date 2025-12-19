package io.dala.aitests.viewmodel

import com.google.ai.client.generativeai.GenerativeModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.dala.aitests.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {
    private val generativeModel = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = BuildConfig.apiKey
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