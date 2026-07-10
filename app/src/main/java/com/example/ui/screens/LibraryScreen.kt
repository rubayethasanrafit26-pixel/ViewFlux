package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.VideoEntity
import com.example.ui.viewmodel.VideoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    viewModel: VideoViewModel,
    onVideoClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val watchLater by viewModel.watchLater.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val downloads by viewModel.downloads.collectAsState()
    val likedVideos by viewModel.likedVideos.collectAsState()
    val watchHistory by viewModel.watchHistory.collectAsState()

    // Profile State Handles
    val currentUserName by viewModel.currentUserName.collectAsState()
    val currentUserUsername by viewModel.currentUserUsername.collectAsState()
    val currentUserAvatar by viewModel.currentUserAvatar.collectAsState()
    val currentUserCover by viewModel.currentUserCover.collectAsState()

    // Dialog state for editing profile
    var showEditProfileDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0A)), // True Deep Obsidian
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- 1. User Profile Header Box ---
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                // Cover photo backdrop
                AsyncImage(
                    model = currentUserCover,
                    contentDescription = "Cover Backdrop",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp),
                    contentScale = ContentScale.Crop
                )

                // Profile Avatar positioned overlapping
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 16.dp)
                        .offset(y = 10.dp)
                ) {
                    AsyncImage(
                        model = currentUserAvatar,
                        contentDescription = "User Avatar",
                        modifier = Modifier
                            .size(70.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .padding(2.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }

                // Edit Profile Icon Button
                IconButton(
                    onClick = { showEditProfileDialog = true },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                        .testTag("edit_profile_btn")
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit Profile", tint = Color.White)
                }
            }
        }

        // --- 2. Profile Details & Settings ---
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = currentUserName,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "@$currentUserUsername • Creator Channel",
                    fontSize = 12.sp,
                    color = Color(0xFF94A3B8) // Muted Slate
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Toggle Theme Row in settings (Sophisticated Dark custom container)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF121212), RoundedCornerShape(16.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val isDark by viewModel.isDarkMode.collectAsState()
                        Icon(
                            imageVector = if (isDark) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                            contentDescription = "Theme",
                            tint = Color(0xFF06B6D4) // Cyan active theme toggle
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = "Cinema Dark Mode", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    val isDark by viewModel.isDarkMode.collectAsState()
                    Switch(
                        checked = isDark,
                        onCheckedChange = { viewModel.toggleTheme() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF06B6D4),
                            uncheckedThumbColor = Color(0xFF94A3B8),
                            uncheckedTrackColor = Color(0xFF1E293B)
                        )
                    )
                }
            }
        }

        // --- 3. Watch History Shelf ---
        item {
            LibraryListShelf(
                title = "Watch History",
                count = watchHistory.size,
                videos = watchHistory,
                onVideoClick = onVideoClick,
                emptyTip = "No watch history. Start streaming!"
            )
        }

        // --- 4. Liked Videos Shelf ---
        item {
            LibraryListShelf(
                title = "Liked Videos",
                count = likedVideos.size,
                videos = likedVideos,
                onVideoClick = onVideoClick,
                emptyTip = "Liked videos will save here."
            )
        }

        // --- 5. Watch Later Shelf ---
        item {
            LibraryListShelf(
                title = "Saved (Watch Later)",
                count = watchLater.size,
                videos = watchLater,
                onVideoClick = onVideoClick,
                emptyTip = "Bookmark videos to watch later!"
            )
        }

        // --- 6. Downloads Cache (Offline Viewing!) ---
        item {
            LibraryListShelf(
                title = "Offline Downloads Cached",
                count = downloads.size,
                videos = downloads,
                onVideoClick = onVideoClick,
                emptyTip = "No downloaded offline clips found."
            )
        }
    }

    // --- Profile Editing Modal Dialog ---
    if (showEditProfileDialog) {
        var tempName by remember { mutableStateOf(currentUserName) }
        var tempUsername by remember { mutableStateOf(currentUserUsername) }

        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            title = { Text("Update Creator Profile", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = tempName,
                        onValueChange = { tempName = it },
                        label = { Text("Display Name") },
                        modifier = Modifier.testTag("edit_name_input")
                    )
                    OutlinedTextField(
                        value = tempUsername,
                        onValueChange = { tempUsername = it },
                        label = { Text("Username handle") },
                        modifier = Modifier.testTag("edit_username_input")
                    )
                    Text(
                        text = "Note: Changes persist into current workspace profile database instantly.",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateProfile(
                            name = tempName,
                            username = tempUsername,
                            avatar = currentUserAvatar,
                            cover = currentUserCover
                        )
                        showEditProfileDialog = false
                    },
                    modifier = Modifier.testTag("save_profile_btn")
                ) {
                    Text("Save Changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun LibraryListShelf(
    title: String,
    count: Int,
    videos: List<VideoEntity>,
    onVideoClick: (String) -> Unit,
    emptyTip: String
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$title ($count)",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White // High contrast text
            )
        }

        if (videos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .padding(horizontal = 16.dp)
                    .background(
                        Color(0xFF121212), // Sophisticated dark background for empty container
                        RoundedCornerShape(16.dp)
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = emptyTip,
                    fontSize = 12.sp,
                    color = Color(0xFF94A3B8), // Muted slate text
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(videos) { video ->
                    Card(
                        modifier = Modifier
                            .width(140.dp)
                            .clickable { onVideoClick(video.id) },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF121212)), // Sophisticated card surface
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)) // subtle outlines
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(80.dp)
                            ) {
                                AsyncImage(
                                    model = video.thumbnailUrl,
                                    contentDescription = video.title,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(4.dp)
                                        .background(Color.Black.copy(alpha = 0.85f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(text = video.duration, color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Column(modifier = Modifier.padding(6.dp)) {
                                Text(
                                    text = video.title,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White, // White video title
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = video.creatorName,
                                    fontSize = 9.sp,
                                    color = Color(0xFF94A3B8) // Slate creator name
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
