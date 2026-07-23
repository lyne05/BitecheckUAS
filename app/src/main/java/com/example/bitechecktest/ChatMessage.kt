package com.example.bitechecktest

import android.net.Uri

data class ChatMessage(
    val text: String,
    val sender: Sender,
    val imageUri: Uri? = null
)

enum class Sender {
    USER, AI
}
