package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.model.VideoEntity
import com.example.ui.viewmodel.VideoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShortsScreen(
    viewModel: VideoViewModel,
    modifier: Modifier = Modifier
) {
    val shorts by viewModel.shorts.collectAsState()

    if (shorts.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    var currentIndex by remember { mutableStateOf(0) }
    val currentShort = shorts[currentIndex % shorts.size]

    // Animation for Vinyl Disk spinning
    val infiniteTransition = rememberInfiniteTransition()
    val diskRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    // Scroll drag gestures
    var dragOffsetY by remember { mutableStateOf(0f) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        if (dragOffsetY < -100f) {
                            // Drag up -> Next video
                            currentIndex = (currentIndex + 1) % shorts.size
                        } else if (dragOffsetY > 100f) {
                            // Drag down -> Prev video
                            currentIndex = (currentIndex - 1 + shorts.size) % shorts.size
                        }
                        dragOffsetY = 0f
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        dragOffsetY += dragAmount.y
                    }
                )
            }
    ) {
        // --- 1. Immersive Full-Screen Visual Canvas ---
        AsyncImage(
            model = currentShort.thumbnailUrl,
            contentDescription = "Shorts Backdrop",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Vignette Shadow Overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.4f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.75f)
                        )
                    )
                )
        )

        // --- 2. Side Panel Actions Column ---
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Channel Avatar with "+" Sub Button
            Box(
                contentAlignment = Alignment.BottomCenter,
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                AsyncImage(
                    model = currentShort.creatorAvatarUrl,
                    contentDescription = currentShort.creatorName,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .padding(1.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .offset(y = 8.dp)
                        .size(18.dp)
                        .background(Color(0xFF06B6D4), CircleShape) // Cyber Cyan subscription indicator
                        .clickable { viewModel.toggleSubscribe(currentShort.creatorId) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Subscribe",
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            // Like Action
            ShortActionButton(
                icon = if (currentShort.isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                label = "${currentShort.likes / 100}K",
                iconColor = if (currentShort.isLiked) Color.Red else Color.White,
                onClick = { viewModel.toggleLikeVideo(currentShort) }
            )

            // Dislike Action
            ShortActionButton(
                icon = Icons.Filled.ThumbDown,
                label = "Dislike",
                onClick = { viewModel.toggleDislikeVideo(currentShort) }
            )

            // Comments Drawer trigger
            var showCommentsSheet by remember { mutableStateOf(false) }
            ShortActionButton(
                icon = Icons.Filled.Comment,
                label = "${currentShort.commentsCount}",
                onClick = { showCommentsSheet = true }
            )

            // Share Action
            ShortActionButton(
                icon = Icons.Filled.Share,
                label = "Share",
                onClick = {}
            )

            // Audio Disk Rotate visual
            Box(
                modifier = Modifier
                    .rotate(diskRotation)
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.DarkGray)
                    .padding(6.dp)
                    .clip(CircleShape)
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = currentShort.creatorAvatarUrl,
                    contentDescription = "Disk cover",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            // Custom Comments Drawer Overlay (Half sheet simulation)
            if (showCommentsSheet) {
                Dialog(onDismissRequest = { showCommentsSheet = false }) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(400.dp)
                            .padding(horizontal = 8.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0A0A0A)), // True Obsidian Drawer
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Comments (${currentShort.commentsCount})",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(onClick = { showCommentsSheet = false }) {
                                    Icon(Icons.Default.Close, contentDescription = "Close")
                                }
                            }

                            Divider(modifier = Modifier.padding(vertical = 8.dp))

                            // Dummy quick comments list for Shorts
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.Top) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .background(Color.LightGray, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text("Reece", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text("This short loop beat is insane! 🔥 Loop this forever!", fontSize = 12.sp)
                                    }
                                }

                                Row(verticalAlignment = Alignment.Top) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .background(Color.LightGray, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text("Aria Labs", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text("Perfect, thanks for explaining espresso grind sizes simply!", fontSize = 12.sp)
                                    }
                                }
                            }

                            // Input Box
                            var commentText by remember { mutableStateOf("") }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = commentText,
                                    onValueChange = { commentText = it },
                                    placeholder = { Text("Add comment...") },
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                IconButton(onClick = { commentText = "" }) {
                                    Icon(Icons.Filled.Send, contentDescription = "Send")
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- 3. Bottom Information overlay ---
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .fillMaxWidth(0.8f)
        ) {
            // Creator Name Row
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "@${currentShort.creatorName}",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Verified",
                    tint = Color(0xFF06B6D4), // Cyan active verification badge
                    modifier = Modifier.size(13.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Shorts Title
            Text(
                text = currentShort.title,
                color = Color.White,
                fontSize = 13.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Music Sound overlay representation
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.MusicNote,
                    contentDescription = "Original Sound",
                    tint = Color.White,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Original Audio - @${currentShort.creatorName}",
                    color = Color.White,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Infinite simulated timeline loop line
        LinearProgressIndicator(
            progress = { 0.5f },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(3.dp),
            color = Color(0xFF06B6D4), // Cyan timeline indicator
            trackColor = Color.White.copy(alpha = 0.2f),
        )
    }
}

@Composable
fun ShortActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    iconColor: Color = Color.White,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(Color.Black.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconColor,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
