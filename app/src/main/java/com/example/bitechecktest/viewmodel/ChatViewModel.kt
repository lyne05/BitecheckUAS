package com.example.bitechecktest.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import com.example.bitechecktest.ChatMessage
import com.example.bitechecktest.Sender
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ChatHistoryMessage(
    val text: String,
    val sender: Sender,
    val imageUri: String? = null
)

data class ChatHistoryItem(
    val id: String,
    val title: String,
    val createdAt: Long,
    val messages: List<ChatHistoryMessage>
)

class ChatViewModel(application: Application) : AndroidViewModel(application) {
    val activeMessages = mutableStateListOf<ChatMessage>()

    private val firestore = FirebaseFirestore.getInstance()
    private var historyListener: ListenerRegistration? = null
    private var isArchiving = false
    private val _history = MutableStateFlow<List<ChatHistoryItem>>(emptyList())
    val history: StateFlow<List<ChatHistoryItem>> = _history.asStateFlow()

    private fun historyCollection() = FirebaseAuth.getInstance().currentUser?.uid?.let { uid ->
        firestore.collection("users").document(uid).collection("chat_history")
    }

    fun loadHistory() {
        if (historyListener != null) return
        val collection = historyCollection() ?: return
        historyListener = collection.addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) return@addSnapshotListener
            _history.value = snapshot.documents.map { document ->
                val messages = (document.get("messages") as? List<*>)?.mapNotNull { item ->
                    val map = item as? Map<*, *> ?: return@mapNotNull null
                    val text = map["text"] as? String ?: return@mapNotNull null
                    val sender = if (map["sender"] == Sender.USER.name) Sender.USER else Sender.AI
                    ChatHistoryMessage(
                        text = text,
                        sender = sender,
                        imageUri = map["imageUri"]?.toString()?.takeIf { it.isNotBlank() }
                    )
                }.orEmpty()
                ChatHistoryItem(
                    id = document.id,
                    title = document.getString("title") ?: "Chat",
                    createdAt = document.getLong("createdAt") ?: 0L,
                    messages = messages
                )
            }.sortedByDescending { it.createdAt }
        }
    }

    fun addMessage(text: String, sender: Sender, imageUri: android.net.Uri? = null) {
        activeMessages.add(ChatMessage(text, sender, imageUri))
    }

    fun restoreChat(item: ChatHistoryItem) {
        activeMessages.clear()
        activeMessages.addAll(item.messages.map { message ->
            ChatMessage(
                text = message.text,
                sender = message.sender,
                imageUri = message.imageUri?.let { uriString -> runCatching { android.net.Uri.parse(uriString) }.getOrNull() }
            )
        })
    }

    fun deleteHistory(item: ChatHistoryItem) {
        historyCollection()?.document(item.id)?.delete()
    }

    fun renameHistory(item: ChatHistoryItem, newTitle: String) {
        val title = newTitle.trim()
        if (title.isNotEmpty()) historyCollection()?.document(item.id)?.update("title", title)
    }

    fun archiveCurrentChat() {
        if (activeMessages.isEmpty() || isArchiving) return
        isArchiving = true
        val messagesToArchive = activeMessages.toList()
        val messages = messagesToArchive.map {
            buildMap<String, Any> {
                put("text", it.text)
                put("sender", it.sender.name)
                it.imageUri?.let { uri -> put("imageUri", uri.toString()) }
            }
        }
        val savedAt = System.currentTimeMillis()
        val nextNumber = _history.value.mapNotNull { item ->
            item.title.trim().removePrefix("Chat ").toIntOrNull()
        }.maxOrNull()?.plus(1) ?: 1
        val title = "Chat $nextNumber"
        val collection = historyCollection()
        if (collection == null) {
            isArchiving = false
            return
        }
        collection.add(
            mapOf(
                "title" to title,
                "messages" to messages,
                "createdAt" to savedAt
            )
        ).addOnCompleteListener { task ->
            isArchiving = false
            if (task.isSuccessful && activeMessages == messagesToArchive) {
                activeMessages.clear()
            }
        }
    }

    override fun onCleared() {
        historyListener?.remove()
        super.onCleared()
    }
}
