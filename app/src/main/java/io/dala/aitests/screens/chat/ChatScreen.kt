package io.dala.aitests.screens.chat

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.dala.aitests.screens.chat.components.ChatBubble
import io.dala.aitests.screens.chat.components.ChatInputBar
import io.dala.aitests.viewmodel.ChatViewModel
import io.dala.aitests.viewmodel.toBitmap

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: ChatViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val messages by viewModel.chatMessages.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var textInput by remember { mutableStateOf("") }
    var selectedImageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var selectedMode by remember { mutableIntStateOf(0) } // 0: Chat, 1: Generate

    val listState = rememberLazyListState()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let {
            selectedImageBitmap = it.toBitmap(context)
        }
    }

    // autoscroll logic
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Gemini AI",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = { viewModel.resetChat() }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Clear Chat",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                },
            )
        },
        bottomBar = {
            ChatInputBar(
                textInput = textInput,
                onTextChange = { textInput = it },
                selectedImage = selectedImageBitmap,
                selectedMode = selectedMode,
                onModeChange = { selectedMode = it },
                onSendClick = {
                    if (selectedMode == 0) {
                        viewModel.sendPrompt(textInput, selectedImageBitmap)
                    } else {
                        // If an image is present, the model performs 'text-and-image-to-image' editing
                        viewModel.generateImage(textInput, selectedImageBitmap)
                    }
                    textInput = ""
                    selectedImageBitmap = null
                },
                onAddPhotoClick = {
                    photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                isLoading = isLoading
            )
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 12.dp)
        ) {
            items(messages) { message ->
                ChatBubble(message)
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}