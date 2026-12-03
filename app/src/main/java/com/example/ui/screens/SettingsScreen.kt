package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.NoteAdd
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AppBackgroundMode
import com.example.data.AppFontStyle
import com.example.data.AppLanguage
import com.example.data.NewsCategory
import com.example.data.NoteEntity
import com.example.data.UserSettings
import com.example.data.VoiceGender
import com.example.ui.components.GlassCard
import com.example.ui.components.GlobLogoMark
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.GlobPurple
import com.example.ui.theme.GlobPurpleBright
import com.example.ui.theme.GlobPurpleDeep
import com.example.ui.theme.LocalGlobColors
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.viewmodel.YouTubeUiState
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: UserSettings,
    notes: List<NoteEntity>,
    youtubeState: YouTubeUiState,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit,
    onSaveProfile: (String, String) -> Unit,
    onSelectProfilePhoto: (Uri) -> Unit,
    onUpdateNotifications: (Boolean, Boolean, Boolean) -> Unit,
    onUpdateNews: (Boolean, NewsCategory) -> Unit,
    onUpdateFontStyle: (AppFontStyle) -> Unit,
    onUpdateBackgroundMode: (AppBackgroundMode) -> Unit,
    onUpdateLanguage: (AppLanguage) -> Unit,
    onUpdateVoice: (VoiceGender, Float) -> Unit,
    onSaveNote: (String, String) -> Unit,
    onDeleteNote: (Long) -> Unit,
    onAnalyzeYouTube: (String) -> Unit,
    onExportChatPdf: () -> Unit,
    onExportChatTxt: () -> Unit,
    onClearAllChats: () -> Unit,
    onLogoutReset: () -> Unit
) {
    BackHandler { onBack() }

    val globColors = LocalGlobColors.current

    var nameInput by remember(settings.profileName) { mutableStateOf(settings.profileName) }
    var bioInput by remember(settings.profileBio) { mutableStateOf(settings.profileBio) }
    var profileSavedFeedback by remember { mutableStateOf(false) }

    var noteTitle by remember { mutableStateOf("") }
    var noteContent by remember { mutableStateOf("") }
    var youtubeUrl by remember { mutableStateOf("") }

    var showClearConfirm by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }

    var sliderSpeed by remember(settings.voiceSpeed) { mutableFloatStateOf(settings.voiceSpeed) }

    LaunchedEffect(profileSavedFeedback) {
        if (profileSavedFeedback) {
            kotlinx.coroutines.delay(1600L)
            profileSavedFeedback = false
        }
    }

    val avatarPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) onSelectProfilePhoto(uri) }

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
                    text = "Settings",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            GlobLogoMark(size = 32.dp, glowEnabled = false)
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1 & 2. Profile Name, Photo & Bio
            item {
                SettingsSectionCard(
                    icon = Icons.Rounded.Person,
                    title = "1. Profile & Bio"
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        val avatarFile = settings.profileImagePath.takeIf { it.isNotBlank() }?.let { File(it) }
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(globColors.purpleGradient)
                                .clickable {
                                    avatarPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (avatarFile != null && avatarFile.exists()) {
                                AsyncImage(
                                    model = avatarFile,
                                    contentDescription = "Profile photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.AddPhotoAlternate,
                                    contentDescription = "Choose profile photo",
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = settings.profileName.ifBlank { "Set your name" },
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = settings.profileBio.ifBlank { "Add a bio so Glob AI remembers your interests." },
                                style = MaterialTheme.typography.bodySmall,
                                color = globColors.subtleText,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            TextButton(
                                onClick = {
                                    avatarPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            ) {
                                Text("Change Profile Photo")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Profile Name (e.g. Shahmeer)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_profile_name_input")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = bioInput,
                        onValueChange = { bioInput = it },
                        label = { Text("Bio (shown in profile & remembered by AI)") },
                        maxLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_profile_bio_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            onSaveProfile(nameInput, bioInput)
                            profileSavedFeedback = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GlobPurpleDeep),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_save_profile_button")
                    ) {
                        if (profileSavedFeedback) {
                            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Profile Saved")
                        } else {
                            Text("Save Profile & Bio")
                        }
                    }
                }
            }

            // 3. Notifications
            item {
                SettingsSectionCard(
                    icon = Icons.Rounded.Notifications,
                    title = "2. Notifications"
                ) {
                    SettingsToggleRow(
                        label = "Notifications",
                        checked = settings.notificationsEnabled,
                        onCheckedChange = {
                            onUpdateNotifications(it, settings.notificationSound, settings.notificationVibration)
                        }
                    )
                    SettingsToggleRow(
                        label = "Sound",
                        checked = settings.notificationSound,
                        enabled = settings.notificationsEnabled,
                        onCheckedChange = {
                            onUpdateNotifications(settings.notificationsEnabled, it, settings.notificationVibration)
                        }
                    )
                    SettingsToggleRow(
                        label = "Vibration",
                        checked = settings.notificationVibration,
                        enabled = settings.notificationsEnabled,
                        onCheckedChange = {
                            onUpdateNotifications(settings.notificationsEnabled, settings.notificationSound, it)
                        }
                    )
                }
            }

            // 4. News Settings
            item {
                SettingsSectionCard(
                    icon = Icons.Rounded.Newspaper,
                    title = "3. News Preferences"
                ) {
                    SettingsToggleRow(
                        label = "Daily News Feed",
                        checked = settings.newsEnabled,
                        onCheckedChange = { onUpdateNews(it, settings.newsCategory) }
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        NewsCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = settings.newsCategory == cat,
                                onClick = { onUpdateNews(settings.newsEnabled, cat) },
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

            // 5. Font Style
            item {
                SettingsSectionCard(
                    icon = Icons.Rounded.TextFields,
                    title = "4. Font Style"
                ) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppFontStyle.entries.forEach { style ->
                            FilterChip(
                                selected = settings.fontStyle == style,
                                onClick = { onUpdateFontStyle(style) },
                                label = { Text(style.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GlobPurpleDeep,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            // 6. Background Theme
            item {
                SettingsSectionCard(
                    icon = Icons.Rounded.Palette,
                    title = "5. Background"
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppBackgroundMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.backgroundMode == mode,
                                onClick = { onUpdateBackgroundMode(mode) },
                                label = { Text(mode.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GlobPurpleDeep,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            // 7. Language
            item {
                SettingsSectionCard(
                    icon = Icons.Rounded.Language,
                    title = "6. Language"
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AppLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = settings.language == lang,
                                onClick = { onUpdateLanguage(lang) },
                                label = { Text(lang.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GlobPurpleDeep,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            // 8. Voice
            item {
                SettingsSectionCard(
                    icon = Icons.Rounded.RecordVoiceOver,
                    title = "7. Voice"
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        VoiceGender.entries.forEach { gender ->
                            FilterChip(
                                selected = settings.voiceGender == gender,
                                onClick = { onUpdateVoice(gender, sliderSpeed) },
                                label = { Text("${gender.label} Voice") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GlobPurpleDeep,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Voice Speed: ${String.format("%.2fx", sliderSpeed)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = globColors.subtleText
                    )
                    Slider(
                        value = sliderSpeed,
                        onValueChange = { sliderSpeed = it },
                        onValueChangeFinished = { onUpdateVoice(settings.voiceGender, sliderSpeed) },
                        valueRange = 0.6f..1.8f,
                        colors = SliderDefaults.colors(
                            thumbColor = GlobPurpleBright,
                            activeTrackColor = GlobPurpleDeep
                        )
                    )
                }
            }

            // 9. Note Pad inside Settings
            item {
                SettingsSectionCard(
                    icon = Icons.Rounded.NoteAdd,
                    title = "8. Note Pad"
                ) {
                    OutlinedTextField(
                        value = noteTitle,
                        onValueChange = { noteTitle = it },
                        label = { Text("Note Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = noteContent,
                        onValueChange = { noteContent = it },
                        label = { Text("Write your note...") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            if (noteTitle.isNotBlank() || noteContent.isNotBlank()) {
                                onSaveNote(noteTitle, noteContent)
                                noteTitle = ""
                                noteContent = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GlobPurpleDeep),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Note")
                    }

                    if (notes.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = globColors.glassBorder)
                        Spacer(modifier = Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            notes.forEach { note ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = globColors.elevatedSurface,
                                    border = BorderStroke(1.dp, globColors.glassBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = note.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            if (note.content.isNotBlank()) {
                                                Text(
                                                    text = note.content,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = globColors.subtleText
                                                )
                                            }
                                        }
                                        IconButton(onClick = { onDeleteNote(note.id) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Delete note",
                                                tint = ErrorRose
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 10. YouTube Growth Checker
            item {
                SettingsSectionCard(
                    icon = Icons.Rounded.PlayCircleOutline,
                    title = "9. YouTube Growth Checker"
                ) {
                    OutlinedTextField(
                        value = youtubeUrl,
                        onValueChange = { youtubeUrl = it },
                        label = { Text("Paste YouTube Video Link") },
                        placeholder = { Text("https://www.youtube.com/watch?v=...") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("youtube_url_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { onAnalyzeYouTube(youtubeUrl) },
                        enabled = youtubeState !is YouTubeUiState.Loading,
                        colors = ButtonDefaults.buttonColors(containerColor = GlobPurpleDeep),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("youtube_analyze_button")
                    ) {
                        if (youtubeState is YouTubeUiState.Loading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Analyzing Video...")
                        } else {
                            Text("Check Video Growth & Score")
                        }
                    }

                    when (youtubeState) {
                        is YouTubeUiState.Error -> {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = youtubeState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = ErrorRose
                            )
                        }
                        is YouTubeUiState.Success -> {
                            val r = youtubeState.report
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = globColors.elevatedSurface,
                                border = BorderStroke(1.dp, GlobPurple.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = r.detectedTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Channel: ${r.detectedChannel}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = globColors.subtleText
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Growth Score",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                        Text(
                                            text = "${r.score} / 100",
                                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                            color = if (r.score >= 70) SuccessGreen else WarningAmber
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { r.score / 100f },
                                        color = if (r.score >= 70) SuccessGreen else GlobPurpleBright,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                    )
                                    Text("Video Verdict: ${r.videoVerdict}", style = MaterialTheme.typography.labelLarge)
                                    Text("Title Verdict: ${r.titleVerdict}", style = MaterialTheme.typography.labelLarge)
                                    Text("Suggested Title: ${r.titleSuggestion}", style = MaterialTheme.typography.bodySmall)
                                    Text("Thumbnail Suggestion: ${r.thumbnailSuggestion}", style = MaterialTheme.typography.bodySmall)
                                    if (r.improvements.isNotEmpty()) {
                                        Text("What to Improve:", style = MaterialTheme.typography.labelLarge)
                                        r.improvements.forEach { item ->
                                            Text("• $item", style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                        }
                        else -> Unit
                    }
                }
            }

            // 11. Chat History Management (Export + Clear)
            item {
                SettingsSectionCard(
                    icon = Icons.Rounded.History,
                    title = "10. Chat History"
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onExportChatPdf,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export PDF")
                        }
                        OutlinedButton(
                            onClick = onExportChatTxt,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export Text")
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { showClearConfirm = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRose),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Clear All Chat History")
                    }
                }
            }

            // 12 & 13. Help / About & Logout (Reset Session)
            item {
                SettingsSectionCard(
                    icon = Icons.Rounded.HelpOutline,
                    title = "11. Help, About & Session"
                ) {
                    OutlinedButton(
                        onClick = { showHelpDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.HelpOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Help / About Glob AI")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { showLogoutConfirm = true },
                        colors = ButtonDefaults.buttonColors(containerColor = ErrorRose),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Logout (Reset Local Session)")
                    }
                }
            }

            // 14. Version Footer
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Glob AI v1.0.0",
                        style = MaterialTheme.typography.labelMedium,
                        color = globColors.subtleText
                    )
                }
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Clear All Chats?") },
            text = { Text("This will permanently delete all saved conversations from this device.") },
            confirmButton = {
                TextButton(onClick = {
                    onClearAllChats()
                    showClearConfirm = false
                }) { Text("Clear All", color = ErrorRose) }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            title = { Text("Reset Local Session?") },
            text = { Text("Glob AI works without login. Confirming will reset your local profile name, bio, and preferences back to defaults.") },
            confirmButton = {
                TextButton(onClick = {
                    onLogoutReset()
                    showLogoutConfirm = false
                }) { Text("Reset Session", color = ErrorRose) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text("About Glob AI v1.0.0") },
            text = {
                Text(
                    "Glob AI is a full-featured AI workspace with real-time Gemini streaming chat, multimodal image/video/audio/PDF analysis, live voice interview calls, AI image generation, daily learning plans, live Pakistan & world news, YouTube growth scoring, events, and 50+ curated prompts. All chats and notes save offline on your device."
                )
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun SettingsSectionCard(
    icon: ImageVector,
    title: String,
    content: @Composable () -> Unit
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = GlobPurpleBright,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun SettingsToggleRow(
    label: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (enabled) MaterialTheme.colorScheme.onSurface else LocalGlobColors.current.subtleText
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled
        )
    }
}
