package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.ui.screens.AppDestination
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SidebarDrawerContent
import com.example.ui.screens.SplashOverlay
import com.example.ui.screens.ToolTab
import com.example.ui.screens.ToolsHubScreen
import com.example.ui.theme.GlobAiTheme
import com.example.viewmodel.GlobViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        // STEP 2: Render Compose UI
        setContent {
            GlobAiAppRoot()
        }
    }
}

@Composable
private fun GlobAiAppRoot(
    viewModel: GlobViewModel = viewModel()
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val sessions by viewModel.chatSessions.collectAsStateWithLifecycle()
    val activeSessionId by viewModel.activeSessionId.collectAsStateWithLifecycle()
    val searchQuery by viewModel.historySearchQuery.collectAsStateWithLifecycle()
    val messages by viewModel.activeMessages.collectAsStateWithLifecycle()
    val thinkingPhase by viewModel.thinkingPhase.collectAsStateWithLifecycle()
    val streamingText by viewModel.streamingText.collectAsStateWithLifecycle()
    val chatError by viewModel.chatError.collectAsStateWithLifecycle()
    val pendingAttachment by viewModel.pendingAttachment.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val events by viewModel.events.collectAsStateWithLifecycle()
    val learningTasks by viewModel.learningTasks.collectAsStateWithLifecycle()
    val learningLoading by viewModel.learningLoading.collectAsStateWithLifecycle()
    val learningError by viewModel.learningError.collectAsStateWithLifecycle()
    val youtubeState by viewModel.youtubeState.collectAsStateWithLifecycle()
    val imageGenState by viewModel.imageGenState.collectAsStateWithLifecycle()
    val newsState by viewModel.newsState.collectAsStateWithLifecycle()
    val interviewState by viewModel.interviewState.collectAsStateWithLifecycle()

    var showSplash by rememberSaveable { mutableStateOf(true) }
    var destination by rememberSaveable { mutableStateOf(AppDestination.CHAT) }
    var selectedToolTab by rememberSaveable { mutableStateOf(ToolTab.VOICE_INTERVIEW) }
    var draftPrompt by rememberSaveable { mutableStateOf("") }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    GlobAiTheme(
        backgroundMode = settings.backgroundMode,
        fontStyle = settings.fontStyle
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    SidebarDrawerContent(
                        currentDestination = destination,
                        settings = settings,
                        sessions = sessions,
                        activeSessionId = activeSessionId,
                        searchQuery = searchQuery,
                        onSearchQueryChange = viewModel::setHistorySearchQuery,
                        onNavigate = { destination = it },
                        onNewChat = {
                            viewModel.startNewChat()
                            draftPrompt = ""
                        },
                        onSelectSession = viewModel::selectChatSession,
                        onRenameSession = viewModel::renameChatSession,
                        onDeleteSession = viewModel::deleteChatSession,
                        onCloseDrawer = { scope.launch { drawerState.close() } }
                    )
                }
            ) {
                when (destination) {
                    AppDestination.CHAT -> ChatScreen(
                        settings = settings,
                        messages = messages,
                        thinkingPhase = thinkingPhase,
                        streamingText = streamingText,
                        chatError = chatError,
                        pendingAttachment = pendingAttachment,
                        isOnline = isOnline,
                        draftPrompt = draftPrompt,
                        onDraftPromptChange = { draftPrompt = it },
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                        onOpenVoiceInterview = {
                            selectedToolTab = ToolTab.VOICE_INTERVIEW
                            destination = AppDestination.TOOLS
                        },
                        onOpenToolsHub = {
                            selectedToolTab = ToolTab.PROMPTS
                            destination = AppDestination.TOOLS
                        },
                        onSelectPersonality = viewModel::updatePersonality,
                        onSendMessage = viewModel::sendChatMessage,
                        onCancelGeneration = viewModel::cancelGeneration,
                        onNewChat = {
                            viewModel.startNewChat()
                            draftPrompt = ""
                        },
                        onAttachUri = viewModel::attachUri,
                        onClearAttachment = viewModel::clearAttachment,
                        onRegenerate = viewModel::regenerateResponse,
                        onToggleReaction = viewModel::toggleReaction,
                        onSpeakMessage = viewModel::speakMessage,
                        onExportPdf = { viewModel.exportActiveOrAllChats(asPdf = true) },
                        onDismissError = viewModel::dismissChatError
                    )

                    AppDestination.TOOLS -> ToolsHubScreen(
                        initialTab = selectedToolTab,
                        settings = settings,
                        interviewState = interviewState,
                        imageGenState = imageGenState,
                        learningTasks = learningTasks,
                        learningLoading = learningLoading,
                        learningError = learningError,
                        newsState = newsState,
                        events = events,
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                        onBack = { destination = AppDestination.CHAT },
                        onLaunchPromptInChat = { promptText ->
                            destination = AppDestination.CHAT
                            if (promptText.endsWith(" ")) {
                                draftPrompt = promptText
                            } else {
                                viewModel.sendChatMessage(promptText)
                            }
                        },
                        onStartInterview = viewModel::startInterviewCall,
                        onSubmitInterviewAnswer = viewModel::submitInterviewAnswer,
                        onSetInterviewListening = viewModel::setInterviewListening,
                        onEndInterviewAndScore = viewModel::endInterviewAndScore,
                        onClearInterviewEval = viewModel::clearInterviewEvaluation,
                        onGenerateImage = viewModel::generateAiImage,
                        onGenerateLearningPlan = viewModel::generateLearningPlan,
                        onToggleLearningTask = viewModel::toggleLearningTask,
                        onDeleteLearningTask = viewModel::deleteLearningTask,
                        onRefreshNews = viewModel::refreshNews,
                        onCreateEvent = viewModel::createEvent,
                        onToggleEventReminder = viewModel::toggleEventReminder,
                        onDeleteEvent = viewModel::deleteEvent
                    )

                    AppDestination.SETTINGS -> SettingsScreen(
                        settings = settings,
                        notes = notes,
                        youtubeState = youtubeState,
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                        onBack = { destination = AppDestination.CHAT },
                        onSaveProfile = viewModel::saveProfile,
                        onSelectProfilePhoto = viewModel::setProfilePhoto,
                        onUpdateNotifications = viewModel::updateNotifications,
                        onUpdateNews = viewModel::updateNewsSettings,
                        onUpdateFontStyle = viewModel::updateFontStyle,
                        onUpdateBackgroundMode = viewModel::updateBackgroundMode,
                        onUpdateLanguage = viewModel::updateLanguage,
                        onUpdateVoice = viewModel::updateVoice,
                        onSaveNote = { title, content -> viewModel.saveNote(title, content) },
                        onDeleteNote = viewModel::deleteNote,
                        onAnalyzeYouTube = viewModel::analyzeYouTubeVideo,
                        onExportChatPdf = { viewModel.exportActiveOrAllChats(asPdf = true) },
                        onExportChatTxt = { viewModel.exportActiveOrAllChats(asPdf = false) },
                        onClearAllChats = viewModel::clearAllChats,
                        onLogoutReset = viewModel::resetSessionLogout
                    )
                }
            }

            SplashOverlay(
                visible = showSplash,
                onFinished = { showSplash = false }
            )
        }
    }
}
