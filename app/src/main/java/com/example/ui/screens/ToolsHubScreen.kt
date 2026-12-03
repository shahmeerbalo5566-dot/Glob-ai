package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.EventEntity
import com.example.data.LearningTaskEntity
import com.example.data.NewsCategory
import com.example.data.PromptLibraryData
import com.example.data.UserSettings
import com.example.ui.components.GlassCard
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.GlobIndigo
import com.example.ui.theme.GlobPurple
import com.example.ui.theme.GlobPurpleBright
import com.example.ui.theme.GlobPurpleDeep
import com.example.ui.theme.LocalGlobColors
import com.example.ui.theme.SuccessGreen
import com.example.utils.ExportHelper
import com.example.utils.FeedbackHelper
import com.example.viewmodel.ImageGenUiState
import com.example.viewmodel.InterviewCallState
import com.example.viewmodel.NewsUiState
import java.util.Locale

enum class ToolTab(val label: String, val icon: ImageVector) {
    VOICE_INTERVIEW("Voice Interview", Icons.Rounded.Call),
    IMAGE_STUDIO("Image Gen", Icons.Rounded.Image),
    LEARNING_PLAN("Learning Plan", Icons.Rounded.School),
    NEWS("Daily News", Icons.Rounded.Newspaper),
    EVENTS("Events", Icons.Rounded.Event),
    PROMPTS("50+ Prompts", Icons.Rounded.LibraryBooks)
}

@Composable
fun ToolsHubScreen(
    initialTab: ToolTab,
    settings: UserSettings,
    interviewState: InterviewCallState,
    imageGenState: ImageGenUiState,
    learningTasks: List<LearningTaskEntity>,
    learningLoading: Boolean,
    learningError: String?,
    newsState: NewsUiState,
    events: List<EventEntity>,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit,
    onLaunchPromptInChat: (String) -> Unit,
    onStartInterview: (String) -> Unit,
    onSubmitInterviewAnswer: (String) -> Unit,
    onSetInterviewListening: (Boolean) -> Unit,
    onEndInterviewAndScore: () -> Unit,
    onClearInterviewEval: () -> Unit,
    onGenerateImage: (String) -> Unit,
    onGenerateLearningPlan: (String, String) -> Unit,
    onToggleLearningTask: (LearningTaskEntity) -> Unit,
    onDeleteLearningTask: (Long) -> Unit,
    onRefreshNews: (NewsCategory) -> Unit,
    onCreateEvent: (String, String, String, Long, Boolean) -> Unit,
    onToggleEventReminder: (EventEntity) -> Unit,
    onDeleteEvent: (EventEntity) -> Unit
) {
    BackHandler { onBack() }

    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }
    val globColors = LocalGlobColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onOpenDrawer) {
                    Icon(Icons.Rounded.Menu, contentDescription = "Open sidebar")
                }
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to chat")
                }
                Text(
                    text = "Premium Features",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = GlobPurpleBright,
                modifier = Modifier.padding(end = 8.dp)
            )
        }

        // Scrollable Tool Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ToolTab.entries.forEach { tab ->
                FilterChip(
                    selected = activeTab == tab,
                    onClick = { activeTab = tab },
                    leadingIcon = {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text(tab.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GlobPurpleDeep,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            when (activeTab) {
                ToolTab.VOICE_INTERVIEW -> VoiceInterviewSection(
                    state = interviewState,
                    languageTag = settings.language.localeTag,
                    onStart = onStartInterview,
                    onSubmitAnswer = onSubmitInterviewAnswer,
                    onSetListening = onSetInterviewListening,
                    onEndAndScore = onEndInterviewAndScore,
                    onReset = onClearInterviewEval
                )
                ToolTab.IMAGE_STUDIO -> ImageStudioSection(
                    state = imageGenState,
                    onGenerate = onGenerateImage
                )
                ToolTab.LEARNING_PLAN -> LearningPlanSection(
                    tasks = learningTasks,
                    loading = learningLoading,
                    error = learningError,
                    onGenerate = onGenerateLearningPlan,
                    onToggleTask = onToggleLearningTask,
                    onDeleteTask = onDeleteLearningTask
                )
                ToolTab.NEWS -> DailyNewsSection(
                    initialCategory = settings.newsCategory,
                    newsState = newsState,
                    onRefresh = onRefreshNews
                )
                ToolTab.EVENTS -> EventsSection(
                    events = events,
                    onCreateEvent = onCreateEvent,
                    onToggleReminder = onToggleEventReminder,
                    onDeleteEvent = onDeleteEvent
                )
                ToolTab.PROMPTS -> PromptLibrarySection(
                    onUsePrompt = onLaunchPromptInChat
                )
            }
        }
    }
}

@Composable
private fun VoiceInterviewSection(
    state: InterviewCallState,
    languageTag: String,
    onStart: (String) -> Unit,
    onSubmitAnswer: (String) -> Unit,
    onSetListening: (Boolean) -> Unit,
    onEndAndScore: () -> Unit,
    onReset: () -> Unit
) {
    val context = LocalContext.current
    val globColors = LocalGlobColors.current
    var roleInput by remember { mutableStateOf(state.role) }
    var typedAnswer by remember { mutableStateOf("") }

    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }
    DisposableEffect(Unit) {
        onDispose { speechRecognizer?.destroy() }
    }

    fun startMicCapture() {
        val recognizer = speechRecognizer ?: return
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { onSetListening(true) }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { onSetListening(false) }
            override fun onError(error: Int) { onSetListening(false) }
            override fun onResults(results: Bundle?) {
                onSetListening(false)
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!spoken.isNullOrBlank()) {
                    onSubmitAnswer(spoken)
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.forLanguageTag(languageTag).toLanguageTag())
        }
        recognizer.startListening(intent)
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startMicCapture()
    }

    val infinite = rememberInfiniteTransition(label = "call_orb")
    val pulse by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "pulse"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "AI Voice Interview Studio",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (!state.isActive && state.evaluation == null) {
                        Text(
                            text = "Start a realistic spoken interview call. Glob AI asks questions aloud, listens to your mic response, and grades your performance out of 100.",
                            style = MaterialTheme.typography.bodySmall,
                            color = globColors.subtleText
                        )
                        OutlinedTextField(
                            value = roleInput,
                            onValueChange = { roleInput = it },
                            label = { Text("Target Role (e.g. Android Engineer, Product Manager)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = { onStart(roleInput) },
                            colors = ButtonDefaults.buttonColors(containerColor = GlobPurpleDeep),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("start_voice_call_button")
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Start Voice Call Interview")
                        }
                    } else if (state.isActive) {
                        val mins = state.elapsedSeconds / 60
                        val secs = state.elapsedSeconds % 60
                        Text(
                            text = "${state.role}  •  ${String.format("%02d:%02d", mins, secs)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = GlobPurpleBright
                        )

                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .scale(if (state.isSpeaking || state.isListening) pulse else 1f)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(listOf(GlobPurpleBright, GlobPurpleDeep))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (state.isListening) Icons.Rounded.Mic else Icons.Rounded.Call,
                                contentDescription = "Active Voice Call",
                                tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Text(
                            text = when {
                                state.isThinking -> "Interviewer is thinking..."
                                state.isSpeaking -> "Interviewer is speaking..."
                                state.isListening -> "Listening to your answer..."
                                else -> "Tap Speak Answer to respond"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = globColors.subtleText
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) startMicCapture()
                                    else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                },
                                enabled = !state.isThinking,
                                colors = ButtonDefaults.buttonColors(containerColor = GlobPurpleDeep),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Speak Answer")
                            }

                            Button(
                                onClick = onEndAndScore,
                                colors = ButtonDefaults.buttonColors(containerColor = ErrorRose),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.CallEnd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("End & Score")
                            }
                        }

                        // Text fallback input during call
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = typedAnswer,
                                onValueChange = { typedAnswer = it },
                                placeholder = { Text("Or type your interview answer...") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    if (typedAnswer.isNotBlank()) {
                                        onSubmitAnswer(typedAnswer)
                                        typedAnswer = ""
                                    }
                                }
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send answer", tint = GlobPurpleBright)
                            }
                        }
                    }

                    if (state.error != null) {
                        Text(state.error, style = MaterialTheme.typography.bodySmall, color = ErrorRose)
                    }
                }
            }
        }

        if (state.evaluation != null) {
            val eval = state.evaluation
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Interview Scorecard", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "${eval.overallScore} / 100",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (eval.overallScore >= 70) SuccessGreen else GlobPurpleBright
                            )
                        }
                        LinearProgressIndicator(
                            progress = { eval.overallScore / 100f },
                            color = GlobPurpleBright,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Text(
                            text = "Communication: ${eval.communicationScore}/100  •  Technical Depth: ${eval.technicalScore}/100",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(eval.verdict, style = MaterialTheme.typography.bodyMedium)
                        if (eval.strengths.isNotEmpty()) {
                            Text("Strengths:", style = MaterialTheme.typography.labelLarge, color = SuccessGreen)
                            eval.strengths.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                        }
                        if (eval.improvements.isNotEmpty()) {
                            Text("Areas to Improve:", style = MaterialTheme.typography.labelLarge, color = GlobPurpleBright)
                            eval.improvements.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                        }
                        OutlinedButton(onClick = onReset, modifier = Modifier.fillMaxWidth()) {
                            Text("Start New Mock Interview")
                        }
                    }
                }
            }
        }

        if (state.transcript.isNotEmpty()) {
            items(state.transcript) { (speaker, line) ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (speaker == "You") GlobPurpleDeep.copy(alpha = 0.25f) else globColors.glassSurface,
                    border = BorderStroke(1.dp, globColors.glassBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = speaker,
                            style = MaterialTheme.typography.labelMedium,
                            color = GlobPurpleBright
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = line, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun ImageStudioSection(
    state: ImageGenUiState,
    onGenerate: (String) -> Unit
) {
    val context = LocalContext.current
    val globColors = LocalGlobColors.current
    var prompt by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("AI Image Studio", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Generate high-resolution artwork from text using Gemini Nano Banana 2.1.",
                        style = MaterialTheme.typography.bodySmall,
                        color = globColors.subtleText
                    )
                    OutlinedTextField(
                        value = prompt,
                        onValueChange = { prompt = it },
                        label = { Text("Describe the image you want to create...") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("image_gen_prompt_input")
                    )
                    Button(
                        onClick = { onGenerate(prompt) },
                        enabled = state !is ImageGenUiState.Loading && prompt.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = GlobPurpleDeep),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("image_gen_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (state is ImageGenUiState.Loading) "Synthesizing Image..." else "Generate Image")
                    }
                }
            }
        }

        item {
            when (state) {
                is ImageGenUiState.Loading -> {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = GlobPurpleBright)
                            Text(
                                text = "Generating image (may take 30-60s)...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = globColors.subtleText
                            )
                        }
                    }
                }
                is ImageGenUiState.Success -> {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                bitmap = state.bitmap.asImageBitmap(),
                                contentDescription = "Generated AI Artwork",
                                contentScale = ContentScale.FillWidth,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            if (state.savedPath != null) {
                                OutlinedButton(
                                    onClick = {
                                        ExportHelper.shareImageFile(context, state.savedPath, "Share Generated Image")
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Share / Save Artwork")
                                }
                            }
                        }
                    }
                }
                is ImageGenUiState.Error -> {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = state.message,
                            color = ErrorRose,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
                is ImageGenUiState.Idle -> Unit
            }
        }
    }
}

@Composable
private fun LearningPlanSection(
    tasks: List<LearningTaskEntity>,
    loading: Boolean,
    error: String?,
    onGenerate: (String, String) -> Unit,
    onToggleTask: (LearningTaskEntity) -> Unit,
    onDeleteTask: (Long) -> Unit
) {
    val tracks = listOf("Student", "English", "Math", "Coding")
    var selectedTrack by remember { mutableStateOf("Coding") }
    var goalInput by remember { mutableStateOf("") }
    val globColors = LocalGlobColors.current

    val trackTasks = remember(tasks, selectedTrack) {
        tasks.filter { it.track == selectedTrack }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Daily Learning Plan", style = MaterialTheme.typography.titleLarge)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        tracks.forEach { track ->
                            FilterChip(
                                selected = selectedTrack == track,
                                onClick = { selectedTrack = track },
                                label = { Text(track) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GlobPurpleDeep,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                    OutlinedTextField(
                        value = goalInput,
                        onValueChange = { goalInput = it },
                        label = { Text("Focus topic (optional, e.g. Jetpack Compose, IELTS)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onGenerate(selectedTrack, goalInput) },
                        enabled = !loading,
                        colors = ButtonDefaults.buttonColors(containerColor = GlobPurpleDeep),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (loading) {
                            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Building Plan...")
                        } else {
                            Text("Generate Today's $selectedTrack Plan")
                        }
                    }
                    if (error != null) {
                        Text(error, color = ErrorRose, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        if (trackTasks.isEmpty()) {
            item {
                Text(
                    text = "No $selectedTrack tasks yet. Tap generate above to build your personalized daily plan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = globColors.subtleText,
                    modifier = Modifier.padding(8.dp)
                )
            }
        } else {
            items(trackTasks, key = { it.id }) { task ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = globColors.glassSurface,
                    border = BorderStroke(1.dp, globColors.glassBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleTask(task) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (task.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = "Toggle completion",
                            tint = if (task.isCompleted) SuccessGreen else GlobPurpleBright
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${task.title} (${task.durationMinutes}m)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = task.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = globColors.subtleText
                            )
                        }
                        IconButton(onClick = { onDeleteTask(task.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete task", tint = globColors.subtleText)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyNewsSection(
    initialCategory: NewsCategory,
    newsState: NewsUiState,
    onRefresh: (NewsCategory) -> Unit
) {
    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }
    val globColors = LocalGlobColors.current

    LaunchedEffect(selectedCategory) {
        onRefresh(selectedCategory)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Live News Briefing", style = MaterialTheme.typography.titleLarge)
                        IconButton(onClick = { onRefresh(selectedCategory) }) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Refresh news", tint = GlobPurpleBright)
                        }
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        NewsCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GlobPurpleDeep,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }

        when (newsState) {
            is NewsUiState.Loading -> {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = GlobPurpleBright)
                    }
                }
            }
            is NewsUiState.Error -> {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(newsState.message, color = ErrorRose, modifier = Modifier.padding(16.dp))
                    }
                }
            }
            is NewsUiState.Success -> {
                items(newsState.articles) { article ->
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${article.source}  •  ${article.publishedAt}",
                                style = MaterialTheme.typography.labelSmall,
                                color = GlobPurpleBright
                            )
                            Text(
                                text = article.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (article.summary.isNotBlank()) {
                                Text(
                                    text = article.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = globColors.subtleText
                                )
                            }
                        }
                    }
                }
            }
            is NewsUiState.Idle -> Unit
        }
    }
}

@Composable
private fun EventsSection(
    events: List<EventEntity>,
    onCreateEvent: (String, String, String, Long, Boolean) -> Unit,
    onToggleReminder: (EventEntity) -> Unit,
    onDeleteEvent: (EventEntity) -> Unit
) {
    val context = LocalContext.current
    val globColors = LocalGlobColors.current
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var delayMinutes by remember { mutableStateOf("15") }
    var reminderOn by remember { mutableStateOf(true) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* proceed cleanly either way */ }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Events & Reminders", style = MaterialTheme.typography.titleLarge)
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Event Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("Notes / Location") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = delayMinutes,
                        onValueChange = { delayMinutes = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Remind me in (minutes)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Enable Notification Reminder", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = reminderOn, onCheckedChange = { reminderOn = it })
                    }
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                if (reminderOn && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (!granted) notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                                val mins = delayMinutes.toLongOrNull() ?: 15L
                                onCreateEvent(title, desc, "In $mins min", mins, reminderOn)
                                title = ""
                                desc = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GlobPurpleDeep),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Create Event")
                    }
                }
            }
        }

        items(events, key = { it.id }) { event ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(event.title, style = MaterialTheme.typography.titleMedium)
                        if (event.description.isNotBlank()) {
                            Text(event.description, style = MaterialTheme.typography.bodySmall, color = globColors.subtleText)
                        }
                        Text(event.dateTimeLabel, style = MaterialTheme.typography.labelSmall, color = GlobPurpleBright)
                    }
                    Switch(
                        checked = event.reminderEnabled,
                        onCheckedChange = { onToggleReminder(event) }
                    )
                    IconButton(
                        onClick = {
                            FeedbackHelper.shareText(
                                context,
                                "Event: ${event.title}",
                                "Event: ${event.title}\n${event.description}\nScheduled: ${event.dateTimeLabel}"
                            )
                        }
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = "Share event", tint = GlobPurpleBright)
                    }
                    IconButton(onClick = { onDeleteEvent(event) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete event", tint = ErrorRose)
                    }
                }
            }
        }
    }
}

@Composable
private fun PromptLibrarySection(
    onUsePrompt: (String) -> Unit
) {
    val globColors = LocalGlobColors.current
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val filtered = remember(search, selectedCategory) {
        PromptLibraryData.prompts.filter { p ->
            val catOk = selectedCategory == "All" || p.category == selectedCategory
            val qOk = search.isBlank() ||
                p.title.contains(search, ignoreCase = true) ||
                p.prompt.contains(search, ignoreCase = true)
            catOk && qOk
        }
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Search 54 curated prompts...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PromptLibraryData.categories.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GlobPurpleDeep,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.id }) { item ->
                Surface(
                    onClick = { onUsePrompt(item.prompt) },
                    shape = RoundedCornerShape(16.dp),
                    color = globColors.glassSurface,
                    border = BorderStroke(1.dp, globColors.glassBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = item.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = GlobPurpleBright
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = item.prompt,
                            style = MaterialTheme.typography.bodySmall,
                            color = globColors.subtleText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
