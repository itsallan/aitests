package io.dala.aitests.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import com.google.ai.client.generativeai.GenerativeModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.ai.client.generativeai.type.content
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

    fun sendImagePrompt(userPrompt: String, selectedImage: Bitmap?) {
        viewModelScope.launch {
            try {
                val inputContent = content {
                    selectedImage?.let { image(it) }
                    text(userPrompt)
                }

                // them we capture the response and update the state flow
                val response = generativeModel.generateContent(inputContent)
                chatResponse.value = response.text ?: "No response received"

            } catch (e: Exception) {
                chatResponse.value = "Error: ${e.localizedMessage}"
            }
        }
    }
}

fun Uri.toBitmap(context: Context): Bitmap {
    val source = ImageDecoder.createSource(context.contentResolver, this)
    return ImageDecoder.decodeBitmap(source)
}