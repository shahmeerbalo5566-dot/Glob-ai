package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.data.AiPersonality
import com.example.data.ChatMessageEntity
import com.example.data.UserSettings
import com.example.ui.components.GlassCard
import com.example.ui.components.GlobLogoMark
import com.example.ui.components.MarkdownCodeMessage
import com.example.ui.components.ThinkingCookingIndicator
import com.example.ui.theme.GlobPurple
import com.example.ui.theme.GlobPurpleBright
import com.example.ui.theme.GlobPurpleDeep
import com.example.ui.theme.LocalGlobColors
import com.example.ui.theme.NewChatButtonBg
import com.example.ui.theme.WarningAmber
import com.example.utils.FeedbackHelper
import com.example.utils.PreparedAttachment
import com.example.viewmodel.ThinkingPhase
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatScreen(
    settings: UserSettings,
    messages: List<ChatMessageEntity>,
    thinkingPhase: ThinkingPhase,
    streamingText: String,
    chatError: String?,
    pendingAttachment: PreparedAttachment?,
    isOnline: Boolean,
    draftPrompt: String,
    onDraftPromptChange: (String) -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenVoiceInterview: () -> Unit,
    onOpenToolsHub: () -> Unit,
    onSelectPersonality: (AiPersonality) -> Unit,
    onSendMessage: (String, Boolean) -> Unit,
    onCancelGeneration: () -> Unit,
    onNewChat: () -> Unit,
    onAttachUri: (android.net.Uri) -> Unit,
    onClearAttachment: () -> Unit,
    onRegenerate: (ChatMessageEntity) -> Unit,
    onToggleReaction: (ChatMessageEntity, Boolean) -> Unit,
    onSpeakMessage: (String) -> Unit,
    onExportPdf: () -> Unit,
    onDismissError: () -> Unit
) {
    val context = LocalContext.current
    val globColors = LocalGlobColors.current
    val listState = rememberLazyListState()

    var showAttachMenu by remember { mutableStateOf(false) }
    var showPersonalityMenu by remember { mutableStateOf(false) }
    var isVoiceListening by remember { mutableStateOf(false) }

    // Zero-permission Photo Picker for images and videos
    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) onAttachUri(uri) }

    val videoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) onAttachUri(uri) }

    val docPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onAttachUri(uri) }

    // SpeechRecognizer for Voice Chat
    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    DisposableEffect(Unit) {
        onDispose { speechRecognizer?.destroy() }
    }

    fun startVoiceRecognition() {
        val recognizer = speechRecognizer ?: run {
            onDraftPromptChange("Voice recognition unavailable on this device.")
            return
        }
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { isVoiceListening = true }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { isVoiceListening = false }
            override fun onError(error: Int) { isVoiceListening = false }
            override fun onResults(results: Bundle?) {
                isVoiceListening = false
                val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!text.isNullOrBlank()) {
                    onSendMessage(text, true)
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.forLanguageTag(settings.language.localeTag).toLanguageTag())
        }
        recognizer.startListening(intent)
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startVoiceRecognition()
    }

    LaunchedEffect(messages.size, streamingText, thinkingPhase) {
        if (messages.isNotEmpty() || streamingText.isNotEmpty() || thinkingPhase != ThinkingPhase.NONE) {
            val target = (messages.size + 1).coerceAtLeast(0)
            listState.animateScrollToItem(target)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Ambient top purple glow
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(globColors.ambientGlow, Color.Transparent)
                    )
                )
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // Top App Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier.testTag("sidebar_toggle_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Menu,
                            contentDescription = "Open sidebar",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    Text(
                        text = "Glob AI",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    // Personality selector chip
                    Box {
                        Surface(
                            onClick = { showPersonalityMenu = true },
                            shape = RoundedCornerShape(20.dp),
                            color = globColors.glassSurface,
                            border = BorderStroke(1.dp, globColors.glassBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Psychology,
                                    contentDescription = "AI Personality",
                                    tint = GlobPurpleBright,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = settings.personality.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showPersonalityMenu,
                            onDismissRequest = { showPersonalityMenu = false }
                        ) {
                            AiPersonality.entries.forEach { persona ->
                                DropdownMenuItem(
                                    text = { Text(persona.label) },
                                    trailingIcon = {
                                        if (persona == settings.personality) {
                                            Icon(Icons.Rounded.Check, contentDescription = null, tint = GlobPurpleBright)
                                        }
                                    },
                                    onClick = {
                                        onSelectPersonality(persona)
                                        showPersonalityMenu = false
                                    }
                                )
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (messages.isNotEmpty()) {
                        IconButton(onClick = onExportPdf) {
                            Icon(
                                imageVector = Icons.Rounded.PictureAsPdf,
                                contentDescription = "Export PDF",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(
                        onClick = onOpenVoiceInterview,
                        modifier = Modifier.testTag("top_voice_call_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Call,
                            contentDescription = "Voice Interview Call",
                            tint = GlobPurpleBright
                        )
                    }
                    IconButton(
                        onClick = onOpenToolsHub,
                        modifier = Modifier.testTag("top_tools_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Premium Features",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            // Offline Banner
            AnimatedVisibility(visible = !isOnline) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = WarningAmber.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WifiOff,
                            contentDescription = null,
                            tint = WarningAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "You are offline — your chats are saved locally",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            // Error Banner
            AnimatedVisibility(visible = chatError != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = chatError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onDismissError, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "Dismiss", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            // Main Chat Content vs Empty Home State
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                if (messages.isEmpty() && thinkingPhase == ThinkingPhase.NONE && streamingText.isEmpty()) {
                    // Empty Home Chat Screen with Glob AI Logo + "Hi, what to cook [Name]?" + Chips
                    Column(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        AnimatedVisibility(
                            visible = messages.isEmpty(),
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            GlobLogoMark(size = 86.dp, glowEnabled = true)
                        }

                        Spacer(modifier = Modifier.height(22.dp))

                        val greetingTitle = if (settings.profileName.isNotBlank()) {
                            "Hi, what to cook ${settings.profileName}?"
                        } else {
                            "Hi, what to cook?"
                        }

                        Text(
                            text = greetingTitle,
                            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("home_greeting_text")
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Ask anything, upload media or documents, write syntax-highlighted code, or start a voice interview.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = globColors.subtleText,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        val suggestions = listOf(
                            Triple("Write Essay", Icons.Rounded.EditNote, "Write a well-structured, persuasive essay with clear arguments on "),
                            Triple("Make CV", Icons.Rounded.WorkOutline, "Help me build a modern, ATS-friendly professional CV. Ask me for my experience or draft a strong template."),
                            Triple("Cooking Recipe", Icons.Rounded.RestaurantMenu, "Give me an authentic, detailed step-by-step recipe for Pakistani Chicken Karahi with exact measurements."),
                            Triple("Code Maker", Icons.Rounded.Code, "Write clean, well-commented production code in Kotlin or Python for "),
                            Triple("Interview Prep", Icons.Rounded.Call, "")
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            suggestions.forEach { (label, icon, prompt) ->
                                SuggestionChipPill(
                                    label = label,
                                    icon = icon,
                                    onClick = {
                                        if (label == "Interview Prep") {
                                            onOpenVoiceInterview()
                                        } else if (prompt.endsWith(" ")) {
                                            onDraftPromptChange(prompt)
                                        } else {
                                            onSendMessage(prompt, false)
                                        }
                                    }
                                )
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 720.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(messages, key = { it.id }) { msg ->
                            ChatMessageBubble(
                                message = msg,
                                onCopy = { FeedbackHelper.copyToClipboard(context, "Glob AI", msg.content) },
                                onShare = { FeedbackHelper.shareText(context, "Glob AI Response", msg.content) },
                                onLike = { onToggleReaction(msg, true) },
                                onDislike = { onToggleReaction(msg, false) },
                                onRegenerate = { onRegenerate(msg) },
                                onSpeak = { onSpeakMessage(msg.content) }
                            )
                        }

                        if (thinkingPhase == ThinkingPhase.THINKING || thinkingPhase == ThinkingPhase.COOKING) {
                            item(key = "thinking_indicator") {
                                ThinkingCookingIndicator(phase = thinkingPhase)
                            }
                        }

                        if (streamingText.isNotBlank()) {
                            item(key = "streaming_bubble") {
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            GlobLogoMark(size = 22.dp, glowEnabled = false)
                                            Text(
                                                text = "Glob AI",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = GlobPurpleBright
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        MarkdownCodeMessage(
                                            content = streamingText,
                                            textColor = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Composer + Prominent Black Round "New Chat" Button
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Pending attachment pill
                if (pendingAttachment != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = globColors.elevatedSurface,
                        border = BorderStroke(1.dp, GlobPurple.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AttachFile,
                                contentDescription = null,
                                tint = GlobPurpleBright,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = pendingAttachment.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            IconButton(onClick = onClearAttachment, modifier = Modifier.size(22.dp)) {
                                Icon(Icons.Rounded.Close, contentDescription = "Remove attachment", modifier = Modifier.size(15.dp))
                            }
                        }
                    }
                }

                // Composer Row + Black Round New Chat Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Black Round Button / Box written "New Chat" near Send Message place
                    Surface(
                        onClick = onNewChat,
                        shape = RoundedCornerShape(26.dp),
                        color = NewChatButtonBg,
                        border = BorderStroke(1.dp, GlobPurple.copy(alpha = 0.65f)),
                        shadowElevation = 6.dp,
                        modifier = Modifier.testTag("bottom_new_chat_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "New Chat",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "New Chat",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }

                    // Main Glass Composer Pill
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(26.dp),
                        color = globColors.glassSurface,
                        border = BorderStroke(1.dp, globColors.glassBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 6.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Attach Media / Video / Audio / PDF / Docs
                            Box {
                                IconButton(
                                    onClick = { showAttachMenu = true },
                                    modifier = Modifier.testTag("attach_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AttachFile,
                                        contentDescription = "Attach file or media",
                                        tint = globColors.subtleText
                                    )
                                }
                                DropdownMenu(
                                    expanded = showAttachMenu,
                                    onDismissRequest = { showAttachMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Image / Photo") },
                                        leadingIcon = { Icon(Icons.Rounded.Image, contentDescription = null) },
                                        onClick = {
                                            showAttachMenu = false
                                            imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Video") },
                                        leadingIcon = { Icon(Icons.Rounded.VideoLibrary, contentDescription = null) },
                                        onClick = {
                                            showAttachMenu = false
                                            videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Audio") },
                                        leadingIcon = { Icon(Icons.Rounded.AudioFile, contentDescription = null) },
                                        onClick = {
                                            showAttachMenu = false
                                            docPicker.launch(arrayOf("audio/*"))
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("PDF / Document / File") },
                                        leadingIcon = { Icon(Icons.Rounded.Description, contentDescription = null) },
                                        onClick = {
                                            showAttachMenu = false
                                            docPicker.launch(arrayOf("application/pdf", "text/*", "*/*"))
                                        }
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = draftPrompt,
                                onValueChange = onDraftPromptChange,
                                placeholder = {
                                    Text(
                                        text = if (isVoiceListening) "Listening..." else "Message Glob AI...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                maxLines = 4,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.Transparent,
                                    unfocusedBorderColor = Color.Transparent,
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("chat_message_input")
                            )

                            // Voice Chat Mic Button
                            IconButton(
                                onClick = {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) startVoiceRecognition()
                                    else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                },
                                modifier = Modifier.testTag("voice_mic_button")
                            ) {
                                Icon(
                                    imageVector = if (isVoiceListening) Icons.Rounded.GraphicEq else Icons.Rounded.Mic,
                                    contentDescription = "Voice chat",
                                    tint = if (isVoiceListening) GlobPurpleBright else globColors.subtleText
                                )
                            }

                            // Send or Stop Button
                            val isGenerating = thinkingPhase != ThinkingPhase.NONE
                            Surface(
                                onClick = {
                                    if (isGenerating) {
                                        onCancelGeneration()
                                    } else if (draftPrompt.isNotBlank() || pendingAttachment != null) {
                                        val msg = draftPrompt
                                        onDraftPromptChange("")
                                        onSendMessage(msg, false)
                                    }
                                },
                                shape = CircleShape,
                                color = if (isGenerating) MaterialTheme.colorScheme.error else GlobPurpleDeep,
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("send_or_stop_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isGenerating) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.Send,
                                        contentDescription = if (isGenerating) "Stop AI" else "Send message",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SuggestionChipPill(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val globColors = LocalGlobColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = globColors.glassSurface,
        border = BorderStroke(1.dp, globColors.glassBorder),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = GlobPurpleBright,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ChatMessageBubble(
    message: ChatMessageEntity,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onLike: () -> Unit,
    onDislike: () -> Unit,
    onRegenerate: () -> Unit,
    onSpeak: () -> Unit
) {
    val globColors = LocalGlobColors.current
    val isUser = message.role == "user"

    if (isUser) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Surface(
                modifier = Modifier.widthIn(max = 310.dp),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 6.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
                color = globColors.userBubbleBg
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    if (!message.attachmentUri.isNullOrBlank() &&
                        message.attachmentMime?.startsWith("image/") == true
                    ) {
                        AsyncImage(
                            model = message.attachmentUri,
                            contentDescription = message.attachmentName ?: "Attached image",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    } else if (!message.attachmentName.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White.copy(alpha = 0.14f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AttachFile,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = message.attachmentName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    Text(
                        text = message.content,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White
                    )
                }
            }
        }
    } else {
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlobLogoMark(size = 22.dp, glowEnabled = false)
                    Text(
                        text = "Glob AI",
                        style = MaterialTheme.typography.labelLarge,
                        color = GlobPurpleBright
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                MarkdownCodeMessage(
                    content = message.content,
                    textColor = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Action Row: Copy, Share, Like, Dislike, Regenerate, Speak
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ActionIconButton(Icons.Rounded.ContentCopy, "Copy", false, onCopy)
                    ActionIconButton(Icons.Rounded.Share, "Share", false, onShare)
                    ActionIconButton(Icons.Rounded.ThumbUp, "Like", message.isLiked, onLike)
                    ActionIconButton(Icons.Rounded.ThumbDown, "Dislike", message.isDisliked, onDislike)
                    ActionIconButton(Icons.Rounded.Refresh, "Regenerate", false, onRegenerate)
                    ActionIconButton(Icons.Rounded.VolumeUp, "Speak aloud", false, onSpeak)
                }
            }
        }
    }
}

@Composable
private fun ActionIconButton(
    icon: ImageVector,
    description: String,
    active: Boolean,
    onClick: () -> Unit
) {
    val globColors = LocalGlobColors.current
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(36.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = if (active) GlobPurpleBright else globColors.subtleText,
            modifier = Modifier.size(18.dp)
        )
    }
}
