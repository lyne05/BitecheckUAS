package com.example.bitechecktest.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.bitechecktest.ChatMessage
import com.example.bitechecktest.R
import com.example.bitechecktest.Sender
import com.example.bitechecktest.viewmodel.ChatHistoryItem
import com.example.bitechecktest.viewmodel.ChatViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ChatBackground = Color(0xFF111315)
private val ChatSurface = Color(0xFF202428)
private val ChatUserBubble = Color(0xFF075D79)
private val ChatAiBubble = Color(0xFF292E33)
private val ChatPrimary = Color(0xFF7DDCF8)
private val ChatText = Color(0xFFF5F7F8)
private val ChatMutedText = Color(0xFFBBC4CA)

class AiChatFragment : Fragment() {
    private val chatViewModel: ChatViewModel by activityViewModels()
    private var selectedImageUri by mutableStateOf<Uri?>(null)

    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                requireContext().contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) {
                // The current image remains available for this session if its provider cannot persist access.
            }
            selectedImageUri = uri
        }
    }

    override fun onCreateView(inflater: android.view.LayoutInflater, container: android.view.ViewGroup?, savedInstanceState: Bundle?): View =
        ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                MaterialTheme {
                    val history by chatViewModel.history.collectAsState()
                    ChatScreen(
                        messages = chatViewModel.activeMessages,
                        history = history,
                        selectedImageUri = selectedImageUri,
                        onGallery = { galleryLauncher.launch(arrayOf("image/*")) },
                        onSend = ::sendMessage,
                        onRemoveImage = { selectedImageUri = null },
                        onRestore = chatViewModel::restoreChat,
                        onDeleteHistory = chatViewModel::deleteHistory,
                        onRenameHistory = chatViewModel::renameHistory
                    )
                }
            }
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        chatViewModel.loadHistory()
    }

    private fun sendMessage(text: String) {
        val image = selectedImageUri
        if (text.isBlank() && image == null) return
        chatViewModel.addMessage(text.ifBlank { "Please check this food photo." }, Sender.USER, image)
        chatViewModel.addMessage(
            if (image != null) "Food photo received. Photo calorie analysis is a placeholder for now."
            else "This chatbot response is a placeholder. Attach a photo from the gallery to try the photo flow.",
            Sender.AI
        )
        selectedImageUri = null
    }
}

@androidx.compose.runtime.Composable
private fun ChatScreen(
    messages: List<ChatMessage>,
    history: List<ChatHistoryItem>,
    selectedImageUri: Uri?,
    onGallery: () -> Unit,
    onSend: (String) -> Unit,
    onRemoveImage: () -> Unit,
    onRestore: (ChatHistoryItem) -> Unit,
    onDeleteHistory: (ChatHistoryItem) -> Unit,
    onRenameHistory: (ChatHistoryItem, String) -> Unit
) {
    var messageText by androidx.compose.runtime.remember { mutableStateOf("") }
    var showingHistory by androidx.compose.runtime.remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Surface(modifier = Modifier.fillMaxSize(), color = ChatBackground) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ChatHeader()
                if (showingHistory) {
                    HistoryList(
                        history = history,
                        onRestore = { onRestore(it); showingHistory = false },
                        onDelete = onDeleteHistory,
                        onRename = onRenameHistory,
                        modifier = Modifier.fillMaxWidth().weight(1f)
                    )
                } else {
                    LazyColumn(state = listState, modifier = Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (messages.isEmpty()) item { EmptyChatState() }
                        items(messages) { ChatBubble(it) }
                    }
                }
                if (!showingHistory && selectedImageUri != null) AttachmentPreview(selectedImageUri, onRemoveImage)
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = onGallery) { Text("Gallery", color = ChatPrimary, fontWeight = FontWeight.SemiBold) }
                    TextButton(onClick = { showingHistory = !showingHistory }) { Text("History", color = ChatMutedText, fontWeight = FontWeight.SemiBold) }
                }
                if (!showingHistory) {
                    TextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Ask about food calories", color = ChatMutedText) },
                        maxLines = 3,
                        shape = RoundedCornerShape(24.dp),
                        trailingIcon = {
                            IconButton(onClick = { onSend(messageText); messageText = "" }, modifier = Modifier.size(42.dp).clip(CircleShape).background(ChatPrimary)) {
                                Icon(painterResource(R.drawable.ic_send), "Send message", tint = ChatBackground, modifier = Modifier.size(21.dp))
                            }
                        },
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = ChatText, unfocusedTextColor = ChatText,
                            focusedContainerColor = ChatSurface, unfocusedContainerColor = ChatSurface,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            cursorColor = ChatPrimary
                        )
                    )
                }
            }
        }
}

@androidx.compose.runtime.Composable
private fun ChatHeader() {
    Card(colors = CardDefaults.cardColors(containerColor = ChatSurface), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text("Bitecheck Assistant", color = ChatText, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Ask about calories or attach a food photo.", color = ChatMutedText, fontSize = 14.sp, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

@androidx.compose.runtime.Composable
private fun EmptyChatState() {
    Card(colors = CardDefaults.cardColors(containerColor = ChatSurface), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Text("Start by typing a food question or choosing a photo from your gallery.", color = ChatMutedText, fontSize = 15.sp, lineHeight = 22.sp, modifier = Modifier.padding(16.dp))
    }
}

@androidx.compose.runtime.Composable
private fun ChatBubble(message: ChatMessage) {
    val isUser = message.sender == Sender.USER
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start) {
        Card(colors = CardDefaults.cardColors(containerColor = if (isUser) ChatUserBubble else ChatAiBubble), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth(0.88f)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (isUser) "YOU" else "Bitecheck", color = ChatPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                if (message.imageUri != null) ChatImage(message.imageUri, Modifier.size(190.dp).clip(RoundedCornerShape(14.dp)))
                Text(message.text, color = ChatText, fontSize = 16.sp, lineHeight = 22.sp)
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun AttachmentPreview(uri: Uri, onRemove: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = ChatSurface), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().height(92.dp)) {
        Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            ChatImage(uri, Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)).align(Alignment.CenterStart))
            Text("Photo ready to attach", color = ChatText, fontSize = 15.sp, fontWeight = FontWeight.Medium, modifier = Modifier.align(Alignment.Center))
            IconButton(onClick = onRemove, modifier = Modifier.size(30.dp).align(Alignment.TopEnd)) { Text("×", color = ChatMutedText, fontSize = 24.sp) }
        }
    }
}

@androidx.compose.runtime.Composable
private fun HistoryList(
    history: List<ChatHistoryItem>,
    onRestore: (ChatHistoryItem) -> Unit,
    onDelete: (ChatHistoryItem) -> Unit,
    onRename: (ChatHistoryItem, String) -> Unit,
    modifier: Modifier
) {
    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (history.isEmpty()) item { EmptyHistoryState() }
        items(history) { item -> HistoryRow(item, onRestore, onDelete, onRename) }
    }
}

@androidx.compose.runtime.Composable
private fun EmptyHistoryState() {
    Card(colors = CardDefaults.cardColors(containerColor = ChatSurface), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Text("No chat history yet.", color = ChatMutedText, modifier = Modifier.padding(16.dp))
    }
}

@androidx.compose.runtime.Composable
private fun HistoryRow(
    item: ChatHistoryItem,
    onRestore: (ChatHistoryItem) -> Unit,
    onDelete: (ChatHistoryItem) -> Unit,
    onRename: (ChatHistoryItem, String) -> Unit
) {
    var expanded by androidx.compose.runtime.remember { mutableStateOf(false) }
    var showRenameDialog by androidx.compose.runtime.remember { mutableStateOf(false) }
    var newTitle by androidx.compose.runtime.remember(item.id) { mutableStateOf(item.title) }
    val dateText = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(item.createdAt))
    Card(colors = CardDefaults.cardColors(containerColor = ChatSurface), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.fillMaxWidth(0.82f)) {
                Text(item.title, color = ChatText, fontWeight = FontWeight.Medium, maxLines = 1)
                Text(dateText, color = ChatMutedText, fontSize = 12.sp, modifier = Modifier.padding(top = 3.dp))
            }
            Box {
                IconButton(onClick = { expanded = true }) { Text("⋮", color = ChatMutedText, fontSize = 22.sp) }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    DropdownMenuItem(text = { Text("Restore") }, onClick = { expanded = false; onRestore(item) })
                    DropdownMenuItem(text = { Text("Rename") }, onClick = {
                        expanded = false
                        newTitle = item.title
                        showRenameDialog = true
                    })
                    DropdownMenuItem(text = { Text("Delete") }, onClick = { expanded = false; onDelete(item) })
                }
            }
        }
    }
    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Rename chat") },
            text = {
                TextField(
                    value = newTitle,
                    onValueChange = { newTitle = it },
                    singleLine = true,
                    placeholder = { Text("Chat name") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onRename(item, newTitle)
                    showRenameDialog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showRenameDialog = false }) { Text("Cancel") } }
        )
    }
}

@androidx.compose.runtime.Composable
private fun ChatImage(uri: Uri, modifier: Modifier = Modifier) = AndroidView(
    factory = { context -> ImageView(context).apply { scaleType = ImageView.ScaleType.CENTER_CROP } },
    update = {
        it.setImageURI(null)
        it.setImageURI(uri)
    },
    modifier = modifier
)
