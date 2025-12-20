package io.dala.aitests.domain.models

import android.graphics.Bitmap

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val image: Bitmap? = null
)