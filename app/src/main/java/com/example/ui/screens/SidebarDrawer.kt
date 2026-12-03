package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.ChatSessionEntity
import com.example.data.UserSettings
import com.example.ui.components.GlobLogoMark
import com.example.ui.theme.GlobPurple
import com.example.ui.theme.GlobPurpleBright
import com.example.ui.theme.LocalGlobColors
import com.example.ui.theme.NewChatButtonBg
import java.io.File

enum class AppDestination {
    CHAT, TOOLS, SETTINGS
}

@Composable
fun SidebarDrawerContent(
    currentDestination: AppDestination,
    settings: UserSettings,
    sessions: List<ChatSessionEntity>,
    activeSessionId: Long?,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onNavigate: (AppDestination) -> Unit,
    onNewChat: () -> Unit,
    onSelectSession: (Long) -> Unit,
    onRenameSession: (Long, String) -> Unit,
    onDeleteSession: (Long) -> Unit,
    onCloseDrawer: () -> Unit
) {
    val globColors = LocalGlobColors.current
    var renamingSession by remember { mutableStateOf<ChatSessionEntity?>(null) }
    var renameInput by remember { mutableStateOf("") }

    ModalDrawerSheet(
        modifier = Modifier.width(310.dp),
        drawerContainerColor = MaterialTheme.colorScheme.surface,
        windowInsets = WindowInsets(0, 0, 0, 0)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Top Header: GLOB + Logo + Close Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlobLogoMark(size = 38.dp, glowEnabled = false)
                    Column {
                        Text(
                            text = "GLOB",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "AI Studio Pro",
                            style = MaterialTheme.typography.labelSmall,
                            color = GlobPurpleBright
                        )
                    }
                }
                IconButton(
                    onClick = onCloseDrawer,
                    modifier = Modifier.testTag("drawer_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close sidebar",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Primary New Chat Pill inside Sidebar
            Surface(
                onClick = {
                    onNewChat()
                    onNavigate(AppDestination.CHAT)
                    onCloseDrawer()
                },
                shape = RoundedCornerShape(24.dp),
                color = NewChatButtonBg,
                border = BorderStroke(1.dp, GlobPurple.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("drawer_new_chat_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "New Chat",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Navigation Items
            DrawerNavItem(
                icon = Icons.Rounded.ChatBubbleOutline,
                label = "AI Chat",
                selected = currentDestination == AppDestination.CHAT,
                onClick = {
                    onNavigate(AppDestination.CHAT)
                    onCloseDrawer()
                },
                testTag = "nav_chat"
            )
            Spacer(modifier = Modifier.height(6.dp))
            DrawerNavItem(
                icon = Icons.Rounded.AutoAwesome,
                label = "Premium Features Hub",
                selected = currentDestination == AppDestination.TOOLS,
                onClick = {
                    onNavigate(AppDestination.TOOLS)
                    onCloseDrawer()
                },
                testTag = "nav_tools"
            )
            Spacer(modifier = Modifier.height(6.dp))
            DrawerNavItem(
                icon = Icons.Rounded.Settings,
                label = "Settings & Profile",
                selected = currentDestination == AppDestination.SETTINGS,
                onClick = {
                    onNavigate(AppDestination.SETTINGS)
                    onCloseDrawer()
                },
                testTag = "nav_settings"
            )

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = globColors.glassBorder)
            Spacer(modifier = Modifier.height(12.dp))

            // Bottom Section: Chat History + Search + Rename/Delete
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = null,
                    tint = GlobPurpleBright,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Chat History",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search recent chat", style = MaterialTheme.typography.bodySmall) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search chats",
                        modifier = Modifier.size(18.dp)
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GlobPurple,
                    unfocusedBorderColor = globColors.glassBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("history_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (sessions.isEmpty()) {
                    item {
                        Text(
                            text = if (searchQuery.isBlank()) "No saved chats yet." else "No matching chats.",
                            style = MaterialTheme.typography.bodySmall,
                            color = globColors.subtleText,
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp)
                        )
                    }
                } else {
                    items(sessions, key = { it.id }) { session ->
                        val isActive = session.id == activeSessionId && currentDestination == AppDestination.CHAT
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isActive) GlobPurple.copy(alpha = 0.18f) else globColors.elevatedSurface.copy(alpha = 0.55f),
                            border = BorderStroke(
                                1.dp,
                                if (isActive) GlobPurple.copy(alpha = 0.6f) else Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectSession(session.id)
                                    onNavigate(AppDestination.CHAT)
                                    onCloseDrawer()
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = session.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = {
                                        renamingSession = session
                                        renameInput = session.title
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Rename chat",
                                        tint = globColors.subtleText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteSession(session.id) },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete chat",
                                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.85f),
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Profile Footer Badge
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                onClick = {
                    onNavigate(AppDestination.SETTINGS)
                    onCloseDrawer()
                },
                shape = RoundedCornerShape(16.dp),
                color = globColors.elevatedSurface,
                border = BorderStroke(1.dp, globColors.glassBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val avatarFile = settings.profileImagePath.takeIf { it.isNotBlank() }?.let { File(it) }
                    if (avatarFile != null && avatarFile.exists()) {
                        AsyncImage(
                            model = avatarFile,
                            contentDescription = "Profile avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(globColors.purpleGradient),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = settings.profileName.firstOrNull()?.uppercase() ?: "G",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = settings.profileName.ifBlank { "Guest Profile" },
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = settings.profileBio.ifBlank { "Tap to customize in Settings" },
                            style = MaterialTheme.typography.labelSmall,
                            color = globColors.subtleText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }

    if (renamingSession != null) {
        AlertDialog(
            onDismissRequest = { renamingSession = null },
            title = { Text("Rename Chat") },
            text = {
                OutlinedTextField(
                    value = renameInput,
                    onValueChange = { renameInput = it },
                    singleLine = true,
                    label = { Text("Chat title") }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        renamingSession?.let { onRenameSession(it.id, renameInput) }
                        renamingSession = null
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { renamingSession = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun DrawerNavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val globColors = LocalGlobColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) GlobPurple.copy(alpha = 0.2f) else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, GlobPurple.copy(alpha = 0.45f)) else null,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) GlobPurpleBright else globColors.subtleText,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.onSurface else globColors.subtleText
            )
        }
    }
}
