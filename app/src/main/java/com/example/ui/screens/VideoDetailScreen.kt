package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.data.local.AppDatabase
import com.example.data.model.CommentEntity
import com.example.data.model.VideoEntity
import com.example.ui.viewmodel.VideoViewModel
import kotlinx.coroutines.delay
import androidx.compose.ui.platform.LocalContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoDetailScreen(
    viewModel: VideoViewModel,
    onBackClick: () -> Unit,
    onRelatedVideoClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val video by viewModel.currentVideo.collectAsState()
    val comments by viewModel.currentVideoComments.collectAsState()
    val allVideos by viewModel.allVideos.collectAsState()
    val isAiLoading by viewModel.isAiLoading.collectAsState()

    if (video == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val currentVid = video!!
    val relatedVideos = allVideos.filter { it.id != currentVid.id }

    // --- Media Controller Local UI States ---
    var isPlaying by remember { mutableStateOf(true) }
    var playbackSpeed by remember { mutableStateOf("1.0x") }
    var videoQuality by remember { mutableStateOf("1080p") }
    var showCaptions by remember { mutableStateOf(true) }
    var videoProgress by remember { mutableStateOf(0.35f) }
    var isMuted by remember { mutableStateOf(false) }

    // Dropdown States
    var showSpeedMenu by remember { mutableStateOf(false) }
    var showQualityMenu by remember { mutableStateOf(false) }

    // Simulating moving timeline progress
    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            delay(1000)
            videoProgress = (videoProgress + 0.01f).coerceAtMost(1f)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0A)) // Deep Obsidian Background
    ) {
        // --- 1. Video Player Container ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .background(Color.Black)
        ) {
            // Mock Video Visual Canvas - High quality screenshot
            AsyncImage(
                model = currentVid.thumbnailUrl,
                contentDescription = "Video playing canvas",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                alpha = if (isPlaying) 0.85f else 0.4f
            )

            // Backdrop filter layer
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.2f))
            )

            // Auto-Captions Overlay
            if (showCaptions) {
                val captionText = currentVid.autoCaptions ?: "Click 'Auto Caption' below to generate AI subtitles dynamically!"
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 44.dp)
                        .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = captionText,
                        color = Color.Yellow,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Controllers Overlay
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top row controller
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    ) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Cast Support Button
                        IconButton(
                            onClick = {},
                            modifier = Modifier.background(Color.Black.copy(alpha = 0.5f), CircleShape)
                        ) {
                            Icon(Icons.Filled.Cast, contentDescription = "Cast", tint = Color.White)
                        }

                        // Quality selector trigger
                        Box {
                            IconButton(
                                onClick = { showQualityMenu = true },
                                modifier = Modifier.background(Color.Black.copy(alpha = 0.5f), CircleShape)
                            ) {
                                Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = Color.White)
                            }
                            DropdownMenu(
                                expanded = showQualityMenu,
                                onDismissRequest = { showQualityMenu = false }
                            ) {
                                listOf("144p", "480p", "720p", "1080p", "4K").forEach { quality ->
                                    DropdownMenuItem(
                                        text = { Text(quality) },
                                        onClick = {
                                            videoQuality = quality
                                            showQualityMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Play / Pause central button
                IconButton(
                    onClick = { isPlaying = !isPlaying },
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .size(54.dp)
                        .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                // Bottom row details
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { isMuted = !isMuted }) {
                                Icon(
                                    imageVector = if (isMuted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                                    contentDescription = "Mute",
                                    tint = Color.White
                                )
                            }
                            Text(
                                text = "${formatProgressTime(videoProgress, currentVid.duration)} / ${currentVid.duration}",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Captions switcher
                            IconButton(onClick = { showCaptions = !showCaptions }) {
                                Icon(
                                    imageVector = Icons.Filled.ClosedCaption,
                                    contentDescription = "Subtitles",
                                    tint = if (showCaptions) MaterialTheme.colorScheme.primary else Color.White
                                )
                            }

                            // Speed selector trigger
                            Box {
                                TextButton(onClick = { showSpeedMenu = true }) {
                                    Text(
                                        text = playbackSpeed,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                DropdownMenu(
                                    expanded = showSpeedMenu,
                                    onDismissRequest = { showSpeedMenu = false }
                                ) {
                                    listOf("0.5x", "1.0x", "1.5x", "2.0x").forEach { speed ->
                                        DropdownMenuItem(
                                            text = { Text(speed) },
                                            onClick = {
                                                playbackSpeed = speed
                                                showSpeedMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Interactive Custom Progress Timeline
                    Slider(
                        value = videoProgress,
                        onValueChange = { videoProgress = it },
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFF06B6D4), // Cyber Cyan Slider Thumb
                            activeTrackColor = Color(0xFF06B6D4), // Cyber Cyan Active Line
                            inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                    )
                }
            }
        }

        // --- 2. Information List & Comments ---
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Video Title
                    Text(
                        text = currentVid.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Meta Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${formatViews(currentVid.views)} • 2 days ago",
                            fontSize = 12.sp,
                            color = Color(0xFF94A3B8) // Muted slate
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .background(
                                    Color(0xFF121212),
                                    RoundedCornerShape(6.dp)
                                )
                                .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = videoQuality,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Buttons Action Strip (Like, Dislike, Share, AI Auto-caption generator, download)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Like/Dislike Dual Column
                        Row(
                            modifier = Modifier
                                .background(
                                    Color(0xFF121212),
                                    RoundedCornerShape(20.dp)
                                )
                                .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(20.dp))
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .clickable { viewModel.toggleLikeVideo(currentVid) }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (currentVid.isLiked) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                                    contentDescription = "Like",
                                    tint = if (currentVid.isLiked) Color(0xFF06B6D4) else Color(0xFF94A3B8),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${currentVid.likes}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (currentVid.isLiked) Color(0xFF06B6D4) else Color.White
                                )
                            }
                            Divider(
                                modifier = Modifier
                                    .height(16.dp)
                                    .width(1.dp),
                                color = Color.White.copy(alpha = 0.1f)
                            )
                            Row(
                                modifier = Modifier
                                    .clickable { viewModel.toggleDislikeVideo(currentVid) }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (currentVid.isDisliked) Icons.Filled.ThumbDown else Icons.Outlined.ThumbDown,
                                    contentDescription = "Dislike",
                                    tint = if (currentVid.isDisliked) Color(0xFF06B6D4) else Color(0xFF94A3B8),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        // Save (Watch Later/Favorites)
                        IconButtonWithLabel(
                            icon = if (currentVid.isSavedWatchLater) Icons.Filled.WatchLater else Icons.Outlined.WatchLater,
                            label = "Watch Later",
                            onClick = { viewModel.toggleWatchLater(currentVid) },
                            active = currentVid.isSavedWatchLater
                        )

                        // Download (Offline cached)
                        IconButtonWithLabel(
                            icon = if (currentVid.isDownloaded) Icons.Filled.DownloadDone else Icons.Outlined.Download,
                            label = if (currentVid.isDownloaded) "Cached" else "Download",
                            onClick = { viewModel.toggleDownload(currentVid) },
                            active = currentVid.isDownloaded
                        )

                        // AI Auto Captions Generator Button (Request!)
                        IconButtonWithLabel(
                            icon = Icons.Filled.AutoAwesome,
                            label = "AI Subtitles",
                            onClick = { viewModel.requestAutoCaptions(currentVid) },
                            active = isAiLoading
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Divider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f))

                    Spacer(modifier = Modifier.height(12.dp))

                    // --- Channel Info Section ---
                    ChannelInfoSection(viewModel = viewModel, channelId = currentVid.creatorId)

                    Spacer(modifier = Modifier.height(12.dp))

                    Divider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f))

                    Spacer(modifier = Modifier.height(12.dp))

                    // --- Expandable description with tags ---
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Color(0xFF121212),
                                RoundedCornerShape(16.dp)
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    ) {
                        Text(
                            text = "Description",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = currentVid.description,
                            fontSize = 12.sp,
                            color = Color(0xFF94A3B8),
                            lineHeight = 16.sp
                        )

                        if (currentVid.tags.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                currentVid.tags.split(",").take(3).forEach { tag ->
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                Color(0xFF06B6D4).copy(alpha = 0.12f),
                                                RoundedCornerShape(6.dp)
                                            )
                                            .border(1.dp, Color(0xFF06B6D4).copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "#${tag.trim()}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF06B6D4)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // --- 3. Comments Title & Input Section ---
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = "Comments (${comments.size})",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Write Comment Box
                    var newCommentText by remember { mutableStateOf("") }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = viewModel.currentUserAvatar.collectAsState().value,
                            contentDescription = "My Avatar",
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedTextField(
                            value = newCommentText,
                            onValueChange = { newCommentText = it },
                            placeholder = { Text("Add standard comment...", fontSize = 12.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(max = 48.dp)
                                .testTag("comment_input"),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (newCommentText.isNotBlank()) {
                                    viewModel.postComment(currentVid.id, newCommentText)
                                    newCommentText = ""
                                }
                            },
                            modifier = Modifier.testTag("comment_submit_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Send,
                                contentDescription = "Post Comment",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            // List comments
            if (comments.isEmpty()) {
                item {
                    Text(
                        text = "Be the first to comment!",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                items(comments) { comment ->
                    CommentItem(
                        comment = comment,
                        onPinToggle = { viewModel.togglePinComment(comment) },
                        onDeleteClick = { viewModel.deleteComment(comment) }
                    )
                }
            }

            // --- 4. Related Videos Shelf ---
            item {
                Text(
                    text = "Up Next (Related Videos)",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(16.dp)
                )
            }

            items(relatedVideos) { itemVideo ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onRelatedVideoClick(itemVideo.id) }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .size(width = 130.dp, height = 80.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            AsyncImage(
                                model = itemVideo.thumbnailUrl,
                                contentDescription = itemVideo.title,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(4.dp)
                                    .background(Color.Black.copy(alpha = 0.8f), RoundedCornerShape(3.dp))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = itemVideo.duration,
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = itemVideo.title,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = itemVideo.creatorName,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${formatViews(itemVideo.views)}",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChannelInfoSection(viewModel: VideoViewModel, channelId: String) {
    val database = AppDatabase.getDatabase(LocalContext.current)
    val channelState = database.videoDao().getChannelById(channelId).collectAsState(initial = null)
    val channel = channelState.value

    if (channel != null) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = channel.avatarUrl,
                    contentDescription = channel.name,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = channel.name,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Verified",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    Text(
                        text = "${formatSubscribers(channel.subscribersCount)} subscribers",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                }
            }

            Button(
                onClick = { viewModel.toggleSubscribe(channel.id) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (channel.isSubscribed) Color(0xFF121212) else Color(0xFF06B6D4),
                    contentColor = if (channel.isSubscribed) Color(0xFF94A3B8) else Color.White
                ),
                shape = RoundedCornerShape(20.dp),
                border = if (channel.isSubscribed) BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)) else null,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                modifier = Modifier.height(34.dp)
            ) {
                Text(
                    text = if (channel.isSubscribed) "Subscribed" else "Subscribe",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun CommentItem(
    comment: CommentEntity,
    onPinToggle: () -> Unit,
    onDeleteClick: () -> Unit
) {
    var isLiked by remember { mutableStateOf(false) }
    var likesCount by remember { mutableStateOf(comment.likes) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .background(
                if (comment.isPinned) MaterialTheme.colorScheme.primary.copy(alpha = 0.05f) else Color.Transparent,
                RoundedCornerShape(8.dp)
            )
            .padding(8.dp)
    ) {
        if (comment.isPinned) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.PushPin,
                    contentDescription = "Pinned",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(11.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Pinned by creator",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            AsyncImage(
                model = comment.authorAvatarUrl,
                contentDescription = comment.authorName,
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = comment.authorName,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Pin toggle or Delete row for actions
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onPinToggle, modifier = Modifier.size(24.dp)) {
                            Icon(
                                imageVector = Icons.Filled.PushPin,
                                contentDescription = "Pin",
                                tint = if (comment.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        IconButton(onClick = onDeleteClick, modifier = Modifier.size(24.dp)) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Delete",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                // Spam indication block
                val isSpam = comment.content.startsWith("[Flagged as Spam]")
                Text(
                    text = comment.content,
                    fontSize = 12.sp,
                    color = if (isSpam) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (isSpam) FontWeight.Medium else FontWeight.Normal,
                    lineHeight = 16.sp
                )

                if (isSpam) {
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .background(
                                MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                                RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "AI Blocked Spam Link",
                            fontSize = 8.sp,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Comment Actions Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable {
                            isLiked = !isLiked
                            likesCount = if (isLiked) likesCount + 1 else likesCount - 1
                        }
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Like Comment",
                            tint = if (isLiked) Color.Red else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$likesCount",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }

                    Text(
                        text = "Reply",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

@Composable
fun IconButtonWithLabel(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    active: Boolean = false
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

fun formatSubscribers(count: Int): String {
    return when {
        count >= 1000000 -> "${"%.1f".format(count / 1000000f)}M"
        count >= 1000 -> "${"%.1f".format(count / 1000f)}K"
        else -> "$count"
    }
}

fun formatProgressTime(progress: Float, totalDuration: String): String {
    // Basic calculation for visual progress timer display
    val parts = totalDuration.split(":")
    if (parts.size < 2) return "0:00"
    val mins = parts[0].toIntOrNull() ?: 0
    val secs = parts[1].toIntOrNull() ?: 0
    val totalSecs = (mins * 60 + secs)
    val currentSecs = (totalSecs * progress).toInt()
    val curMins = currentSecs / 60
    val curSecs = currentSecs % 60
    return "%d:%02d".format(curMins, curSecs)
}
