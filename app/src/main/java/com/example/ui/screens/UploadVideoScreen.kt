package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.VideoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadVideoScreen(
    viewModel: VideoViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isAiLoading by viewModel.isAiLoading.collectAsState()
    val aiTagsSuggestion by viewModel.aiTagsSuggestion.collectAsState()
    val copyrightScanStatus by viewModel.copyrightScanStatus.collectAsState()

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Tech") }
    var visibility by remember { mutableStateOf("Public") }
    var isShort by remember { mutableStateOf(false) }

    val categories = listOf("Tech", "Music", "Explore", "Gaming")
    val visibilities = listOf("Public", "Private", "Draft", "Scheduled")

    var showCategoryMenu by remember { mutableStateOf(false) }
    var showVisibilityMenu by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0A)) // True Obsidian Background
    ) {
        // Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Upload Video Metadata",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Video Title Field
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Video Title") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("upload_title"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF06B6D4),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                    focusedLabelColor = Color(0xFF06B6D4),
                    unfocusedLabelColor = Color(0xFF94A3B8),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            // Video Description Field
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Video Description") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .testTag("upload_description"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF06B6D4),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                    focusedLabelColor = Color(0xFF06B6D4),
                    unfocusedLabelColor = Color(0xFF94A3B8),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            // Category Selector
            Box {
                OutlinedTextField(
                    value = category,
                    onValueChange = {},
                    label = { Text("Category") },
                    readOnly = true,
                    trailingIcon = {
                        IconButton(onClick = { showCategoryMenu = true }) {
                            Icon(Icons.Filled.ArrowDropDown, contentDescription = "Dropdown", tint = Color.White)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF06B6D4),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                        focusedLabelColor = Color(0xFF06B6D4),
                        unfocusedLabelColor = Color(0xFF94A3B8),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
                DropdownMenu(
                    expanded = showCategoryMenu,
                    onDismissRequest = { showCategoryMenu = false },
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat) },
                            onClick = {
                                category = cat
                                showCategoryMenu = false
                            }
                        )
                    }
                }
            }

            // Visibility Selector
            Box {
                OutlinedTextField(
                    value = visibility,
                    onValueChange = {},
                    label = { Text("Visibility") },
                    readOnly = true,
                    trailingIcon = {
                        IconButton(onClick = { showVisibilityMenu = true }) {
                            Icon(Icons.Filled.ArrowDropDown, contentDescription = "Dropdown", tint = Color.White)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF06B6D4),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                        focusedLabelColor = Color(0xFF06B6D4),
                        unfocusedLabelColor = Color(0xFF94A3B8),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
                DropdownMenu(
                    expanded = showVisibilityMenu,
                    onDismissRequest = { showVisibilityMenu = false },
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    visibilities.forEach { vis ->
                        DropdownMenuItem(
                            text = { Text(vis) },
                            onClick = {
                                visibility = vis
                                showVisibilityMenu = false
                            }
                        )
                    }
                }
            }

            // Is Shorts Checkbox Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isShort = !isShort }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = isShort,
                    onCheckedChange = { isShort = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = Color(0xFF06B6D4),
                        checkmarkColor = Color.Black,
                        uncheckedColor = Color.White.copy(alpha = 0.2f)
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(text = "Upload as Short video format", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(text = "Vertical video aspect ratios will be automatically parsed.", fontSize = 11.sp, color = Color(0xFF94A3B8))
                }
            }

            // --- AI Features Column Panel ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color(0xFF121212),
                        RoundedCornerShape(16.dp)
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = "AI Panel", tint = Color(0xFF06B6D4))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "ViewFlux AI Smart Helper", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                // AI Tags Suggester Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Suggested Video Hashtags", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.White)
                    Button(
                        onClick = { viewModel.requestAiTagsSuggestion(title, description) },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF06B6D4),
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(30.dp),
                        enabled = title.isNotBlank() && !isAiLoading
                    ) {
                        Text("Get Tags", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (aiTagsSuggestion.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        aiTagsSuggestion.forEach { tag ->
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFF06B6D4).copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                                    .border(1.dp, Color(0xFF06B6D4).copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(text = "#$tag", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF06B6D4))
                            }
                        }
                    }
                }

                Divider(color = Color.White.copy(alpha = 0.05f))

                // Content ID Scan Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Content ID & Copyright Scan", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.White)
                        Text(text = "Check title & text signatures against copyrighted material before publishing.", fontSize = 10.sp, color = Color(0xFF94A3B8))
                    }
                    Button(
                        onClick = { viewModel.scanCopyrightContentId(title, description) },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF06B6D4),
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(30.dp),
                        enabled = title.isNotBlank() && !isAiLoading
                    ) {
                        Text("Scan Copyright", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (copyrightScanStatus != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (copyrightScanStatus!!.startsWith("CLAIMED")) Color.Yellow.copy(alpha = 0.1f) else Color.Green.copy(alpha = 0.1f),
                                RoundedCornerShape(8.dp)
                            )
                            .border(
                                1.dp,
                                if (copyrightScanStatus!!.startsWith("CLAIMED")) Color.Yellow.copy(alpha = 0.3f) else Color.Green.copy(alpha = 0.3f),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(10.dp)
                    ) {
                        Text(
                            text = copyrightScanStatus!!,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (copyrightScanStatus!!.startsWith("CLAIMED")) Color(0xFFEAB308) else Color(0xFF22C55E)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Submit Button
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        viewModel.uploadCustomVideo(
                            title = title,
                            description = description,
                            category = category,
                            isShort = isShort,
                            isDraft = (visibility == "Draft" || visibility == "Scheduled"),
                            tags = aiTagsSuggestion
                        )
                        onBackClick()
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("submit_upload_btn"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF06B6D4),
                    contentColor = Color.White,
                    disabledContainerColor = Color(0xFF121212),
                    disabledContentColor = Color(0xFF94A3B8)
                ),
                enabled = title.isNotBlank() && !isAiLoading
            ) {
                if (isAiLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("Publish Video Content", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
