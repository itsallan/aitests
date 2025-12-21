package io.dala.aitests.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.util.Log
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.dala.aitests.BuildConfig
import io.dala.aitests.domain.models.ChatMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlin.collections.toMutableList

class ChatViewModel : ViewModel() {
    private val generativeModel = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = BuildConfig.apiKey
    )

    private val imageModel = GenerativeModel(
        modelName = "gemini-2.5-flash-image",
        apiKey = BuildConfig.apiKey
    )

    private var chatSession = generativeModel.startChat()

    val chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val isLoading = MutableStateFlow(false)

    fun sendPrompt(userPrompt: String, selectedImage: Bitmap?) {
        viewModelScope.launch {
            val userMsg = ChatMessage(text = userPrompt, isUser = true, image = selectedImage)
            chatMessages.value += userMsg

            val geminiPlaceholder = ChatMessage(text = "", isUser = false)
            chatMessages.value += geminiPlaceholder

            isLoading.value = true

            try {
                val inputContent = content {
                    selectedImage?.let { image(it) }
                    text(userPrompt)
                }

                chatSession.sendMessageStream(inputContent).collect { chunk ->
                    isLoading.value = false

                    val currentList = chatMessages.value.toMutableList()
                    val lastMsg = currentList.last()
                    currentList[currentList.lastIndex] = lastMsg.copy(
                        text = lastMsg.text + (chunk.text ?: "")
                    )
                    chatMessages.value = currentList
                }
            } catch (e: Exception) {
                isLoading.value = false
                Log.e("ChatViewModel", "Error sending prompt: $e")
            }
        }
    }

    fun generateImage(userPrompt: String, baseImage: Bitmap? = null) {
        viewModelScope.launch {
            try {
                isLoading.value = true

                chatMessages.value += ChatMessage(
                    text = if (baseImage != null) "Editing image: $userPrompt" else "Generating: $userPrompt",
                    isUser = true,
                    image = baseImage
                )

                val inputContent = content {
                    baseImage?.let { image(it) }
                    text(userPrompt)
                }

                val response = imageModel.generateContent(inputContent)

                val generatedBitmap = response.candidates.first().content.parts
                    .filterIsInstance<com.google.ai.client.generativeai.type.ImagePart>()
                    .firstOrNull()?.image

                if (generatedBitmap != null) {
                    chatMessages.value += ChatMessage(
                        text = if (baseImage != null) "Here is your edited image:" else "Image successfully generated.",
                        isUser = false,
                        image = generatedBitmap
                    )
                } else {
                    val fallbackText = response.text ?: "The model couldn't process this request."
                    chatMessages.value += ChatMessage(text = fallbackText, isUser = false)
                }
                isLoading.value = false
            } catch (e: Exception) {
                isLoading.value = false
                Log.e("ChatViewModel", "Process failed: ${e.localizedMessage}")
                chatMessages.value += ChatMessage(text = "Error: ${e.localizedMessage}", isUser = false)
            }
        }
    }

    fun resetChat() {
        chatSession = generativeModel.startChat()
        chatMessages.value = emptyList()
    }
}

fun Uri.toBitmap(context: Context): Bitmap {
    val source = ImageDecoder.createSource(context.contentResolver, this)
    return ImageDecoder.decodeBitmap(source)
}