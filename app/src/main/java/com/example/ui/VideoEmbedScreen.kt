package com.example.ui

import android.app.Activity
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.Resource
import kotlinx.coroutines.delay
import android.content.Intent
import android.content.ActivityNotFoundException
import android.net.Uri
import androidx.compose.foundation.layout.ExperimentalLayoutApi

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun VideoEmbedScreen(
    viewModel: EmbedViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    val url by viewModel.url.collectAsState()
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()
    val selectedPlatform by viewModel.selectedPlatform.collectAsState()
    val embedResult by viewModel.embedResult.collectAsState()
    val urlError by viewModel.urlError.collectAsState()

    var isDropdownExpanded by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    // Side Drawer & Overlay states
    var isDrawerOpen by remember { mutableStateOf(false) }
    var activeOverlaySection by remember { mutableStateOf<String?>(null) } // "how_to", "about", "rate", "exit"

    // Custom gradient colors based on theme
    val primaryGradient = if (isDarkTheme) {
        Brush.linearGradient(
            colors = listOf(Color(0xFFEC4899), Color(0xFFD946EF)) // Fuchsia Pink (Vibrant light purplish reddish)
        )
    } else {
        Brush.linearGradient(
            colors = listOf(Color(0xFFDB2777), Color(0xFF9333EA)) // Deep Pink to Purple (Vivid light purplish reddish)
        )
    }

    val backgroundGradient = if (isDarkTheme) {
        Brush.verticalGradient(
            colors = listOf(Color(0xFF03010C), Color(0xFF07041D)) // Darker purplish-blue close to black
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(Color(0xFFFAFAFA), Color(0xFFEEF2F6)) // Crisp clean white to light gray
        )
    }

    val cardBg = if (isDarkTheme) Color(0xFF0F0B26) else Color.White
    val textColor = if (isDarkTheme) Color.White else Color(0xFF1E293B)
    val subtitleColor = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)

    var showSplashScreen by remember { mutableStateOf(true) }

    if (showSplashScreen) {
        VideoLinkerSplashScreen(onDismiss = { showSplashScreen = false })
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundGradient)
        ) {
            // Main Application Content
            Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_video_linker_logo_1783334721304),
                                contentDescription = "Video Linker Logo",
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Text(
                                text = "Video Linker",
                                fontWeight = FontWeight.Black,
                                fontSize = 20.sp,
                                color = textColor
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { isDrawerOpen = true },
                            modifier = Modifier.testTag("menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Open Slide Menu",
                                tint = textColor,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = if (isDarkTheme) Color(0xFF03010C) else Color.White,
                        titleContentColor = textColor
                    )
                )
            },
            containerColor = Color.Transparent,
            modifier = modifier.fillMaxSize()
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // PREMIUM HERO BANNER using generated image
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Background image
                        Image(
                            painter = painterResource(id = R.drawable.img_video_linker_hero_1783334708417),
                            contentDescription = "Video Linker Cyberpunk banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Dark gradient overlay for modern contrast
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.3f),
                                            Color.Black.copy(alpha = 0.85f)
                                        )
                                    )
                                )
                        )

                        // Banner content text
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(18.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Badge(
                                    containerColor = Color(0xFFEF4444),
                                    contentColor = Color.White
                                ) {
                                    Text(
                                        text = "LIVE",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                                Text(
                                    text = "Offline Generator",
                                    color = Color(0xFF10B981),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    letterSpacing = 0.5.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Convert Links Into Embeds",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 20.sp,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "Instant responsive iframe tags with fully scaled live media preview.",
                                color = Color.White.copy(alpha = 0.75f),
                                fontSize = 11.sp,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                // Platform Dropdown Selection Section
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Source Platform",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )

                    ExposedDropdownMenuBox(
                        expanded = isDropdownExpanded,
                        onExpandedChange = { isDropdownExpanded = !isDropdownExpanded },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("platform_dropdown")
                    ) {
                        OutlinedTextField(
                            value = selectedPlatform,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Selected Platform") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isDropdownExpanded) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = cardBg,
                                unfocusedContainerColor = cardBg,
                                focusedTextColor = textColor,
                                unfocusedTextColor = textColor,
                                focusedLabelColor = MaterialTheme.colorScheme.primary,
                                unfocusedLabelColor = subtitleColor,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = if (isDarkTheme) Color(0xFF451A31) else Color(0xFFFBCFE8),
                                focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
                                unfocusedLeadingIconColor = subtitleColor,
                                focusedTrailingIconColor = MaterialTheme.colorScheme.primary,
                                unfocusedTrailingIconColor = subtitleColor
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )

                        ExposedDropdownMenu(
                            expanded = isDropdownExpanded,
                            onDismissRequest = { isDropdownExpanded = false }
                        ) {
                            val listPlatforms = listOf("YouTube", "Instagram", "TikTok")
                            listPlatforms.forEach { platform ->
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            val (icon, tintColor) = when (platform) {
                                                "YouTube" -> Pair(Icons.Default.PlayCircleOutline, Color(0xFFFF0000))
                                                "Instagram" -> Pair(Icons.Default.CameraAlt, Color(0xFFE1306C))
                                                else -> Pair(Icons.Default.MusicNote, Color(0xFF00F2FE))
                                            }
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = platform,
                                                tint = tintColor,
                                                modifier = Modifier.size(22.dp)
                                            )
                                            Text(
                                                text = platform,
                                                fontWeight = FontWeight.SemiBold,
                                                color = textColor
                                            )
                                        }
                                    },
                                    onClick = {
                                        viewModel.updatePlatform(platform)
                                        isDropdownExpanded = false
                                    },
                                    modifier = Modifier.testTag("platform_item_$platform")
                                )
                            }
                        }
                    }
                }

                // Video URL Text Input Section
                OutlinedTextField(
                    value = url,
                    onValueChange = { viewModel.updateUrl(it) },
                    label = { Text("Video URL Link") },
                    placeholder = {
                        Text(
                            when (selectedPlatform) {
                                "YouTube" -> "https://www.youtube.com/watch?v=..."
                                "Instagram" -> "https://www.instagram.com/p/..."
                                else -> "https://www.tiktok.com/@user/video/..."
                            }
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Link,
                            contentDescription = "URL Link Icon",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    trailingIcon = {
                        Row(
                            modifier = Modifier.padding(end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (url.isNotEmpty()) {
                                IconButton(onClick = { viewModel.updateUrl("") }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear text",
                                        tint = subtitleColor
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    val pasted = clipboardManager.getText()?.text
                                    if (!pasted.isNullOrBlank()) {
                                        viewModel.updateUrl(pasted)
                                        Toast.makeText(context, "Pasted from clipboard", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, "Clipboard is empty", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.testTag("paste_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentPaste,
                                    contentDescription = "Paste from clipboard",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    },
                    isError = urlError != null,
                    supportingText = {
                        if (urlError != null) {
                            Text(
                                text = urlError ?: "",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("url_error_text")
                            )
                        } else {
                            Text("The platform is automatically recognized on paste.")
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = cardBg,
                        unfocusedContainerColor = cardBg,
                        focusedTextColor = textColor,
                        unfocusedTextColor = textColor,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        unfocusedLabelColor = subtitleColor,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = if (isDarkTheme) Color(0xFF451A31) else Color(0xFFFBCFE8),
                        errorBorderColor = MaterialTheme.colorScheme.error,
                        focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
                        unfocusedLeadingIconColor = subtitleColor,
                        focusedTrailingIconColor = MaterialTheme.colorScheme.primary,
                        unfocusedTrailingIconColor = subtitleColor
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("url_input_field")
                )

                // Submit Button Action Section
                Button(
                    onClick = {
                        keyboardController?.hide()
                        focusManager.clearFocus()
                        viewModel.generateEmbed()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .background(primaryGradient, shape = RoundedCornerShape(14.dp))
                        .testTag("generate_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FlashOn,
                            contentDescription = "Generate"
                        )
                        Text(
                            text = "Generate",
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp
                        )
                    }
                }

                // Results UI Area
                AnimatedVisibility(
                    visible = embedResult !is Resource.Idle,
                    enter = fadeIn() + slideInVertically(),
                    exit = fadeOut()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        HorizontalDivider(color = if (isDarkTheme) Color(0xFF451A31) else Color(0xFFFCE7F3))

                        when (val result = embedResult) {
                            is Resource.Loading -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 30.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                        Text(
                                            text = "Parsing video URL...",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }

                            is Resource.Error -> {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.errorContainer
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Warning,
                                            contentDescription = "Error",
                                            tint = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                        Column {
                                            Text(
                                                text = "Resolution Failed",
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onErrorContainer,
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = result.message,
                                                color = MaterialTheme.colorScheme.onErrorContainer,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                    }
                                }
                            }

                            is Resource.Success -> {
                                val response = result.data
                                val embedCode = response.html ?: ""

                                Column(
                                    verticalArrangement = Arrangement.spacedBy(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    // Raw Output Section with copy
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Generated Iframe Code",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = textColor
                                        )

                                        TextButton(
                                            onClick = {
                                                if (embedCode.isNotEmpty()) {
                                                    clipboardManager.setText(AnnotatedString(embedCode))
                                                    Toast.makeText(context, "Iframe code copied!", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            modifier = Modifier.testTag("copy_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ContentCopy,
                                                contentDescription = "Copy Embed",
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Copy Code")
                                        }
                                    }

                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .combinedClickable(
                                                onLongClick = {
                                                    if (embedCode.isNotEmpty()) {
                                                        clipboardManager.setText(AnnotatedString(embedCode))
                                                        Toast.makeText(context, "Iframe code copied!", Toast.LENGTH_SHORT).show()
                                                    }
                                                },
                                                onClick = {}
                                            )
                                            .testTag("raw_code_container"),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isDarkTheme) Color(0xFF040212) else Color(0xFFF1F5F9)
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, if (isDarkTheme) Color(0xFF451A31) else Color(0xFFFBCFE8))
                                    ) {
                                        Box(modifier = Modifier.padding(14.dp)) {
                                            Text(
                                                text = embedCode.ifEmpty { "No iframe string generated." },
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 12.sp,
                                                color = if (isDarkTheme) Color(0xFFF472B6) else Color(0xFFBE185D),
                                                textAlign = TextAlign.Start,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }

                                    // Dynamic aspect ratio based on chosen platform
                                    val previewAspectRatio = when (selectedPlatform) {
                                        "YouTube" -> 16f / 9f
                                        "Instagram" -> {
                                            if (url.contains("/reel/", ignoreCase = true)) {
                                                9f / 16f
                                            } else {
                                                1f       // Square ratio for beautiful Instagram cards
                                            }
                                        }
                                        "TikTok" -> 9f / 16f    // Full vertical video ratio for TikTok reels
                                        else -> 16f / 9f
                                    }

                                    // Interactive Video Preview Section
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Live Video Preview",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = textColor
                                        )
                                        Badge(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        ) {
                                            Text(
                                                text = when (selectedPlatform) {
                                                    "YouTube" -> "16:9 Landscape"
                                                    "Instagram" -> {
                                                        if (url.contains("/reel/", ignoreCase = true)) {
                                                            "9:16 Reel"
                                                        } else {
                                                            "1:1 Square"
                                                        }
                                                    }
                                                    else -> "9:16 Portrait"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(previewAspectRatio)
                                            .testTag("preview_container"),
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.dp, if (isDarkTheme) Color(0xFF451A31) else Color(0xFFFBCFE8)),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                    ) {
                                        if (embedCode.isNotEmpty()) {
                                            VideoWebView(
                                                html = embedCode,
                                                platform = selectedPlatform
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(Color.Black),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "Preview Unavailable",
                                                    color = Color.White,
                                                    style = MaterialTheme.typography.bodyMedium
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            is Resource.Idle -> {
                                // Handled outside
                            }
                        }
                    }
                }

                // Idle Empty State Tip
                if (embedResult is Resource.Idle) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                            .testTag("idle_container"),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDarkTheme) Color(0xFF0F0B26).copy(alpha = 0.6f) else Color(0xFFF8FAFC)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, if (isDarkTheme) Color(0xFF451A31).copy(alpha = 0.5f) else Color(0xFFFCE7F3))
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(24.dp)
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(primaryGradient, alpha = 0.15f),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SmartDisplay,
                                    contentDescription = "Ready",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Text(
                                text = "Awaiting Video Link",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                                color = textColor
                            )
                            Text(
                                text = "Paste a video url above. Our engine instantly recognizes YouTube, Instagram, and TikTok, switches to the correct aspect ratio, and outputs the embedded iframe block with live playback preview.",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = subtitleColor,
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }
        }

        // CUSTOM SLIDING END-DRAWER (RIGHT DRAWER)
        AnimatedVisibility(
            visible = isDrawerOpen,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            // Backdrop Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        isDrawerOpen = false
                    }
            )
        }

        AnimatedVisibility(
            visible = isDrawerOpen,
            enter = slideInHorizontally(initialOffsetX = { it }),
            exit = slideOutHorizontally(targetOffsetX = { it }),
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            // Drawer Content Sheet
            Surface(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(290.dp),
                color = if (isDarkTheme) Color(0xFF03010C) else Color.White,
                tonalElevation = 8.dp,
                shape = RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        // Drawer Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_video_linker_logo_1783334721304),
                                    contentDescription = "Video Linker Logo",
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(6.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Text(
                                    text = "Menu",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 20.sp,
                                    color = textColor
                                )
                            }
                            IconButton(
                                onClick = { isDrawerOpen = false }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close Menu",
                                    tint = textColor
                                )
                            }
                        }

                        HorizontalDivider(color = if (isDarkTheme) Color(0xFF451A31) else Color(0xFFFCE7F3))

                        // Theme Toggler Item
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isDarkTheme) Color(0xFF140C20) else Color(0xFFFFF0F5))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isDarkTheme) Icons.Default.DarkMode else Icons.Default.LightMode,
                                    contentDescription = "Theme Icon",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = if (isDarkTheme) "Dark Mode" else "Light Mode",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor
                                )
                            }
                            Switch(
                                checked = isDarkTheme,
                                onCheckedChange = { viewModel.toggleTheme() },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                                    uncheckedThumbColor = Color.White,
                                    uncheckedTrackColor = Color(0xFFCBD5E1)
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Menu Option: How to Use
                        DrawerMenuItem(
                            icon = Icons.Outlined.HelpOutline,
                            title = "How to Use",
                            color = textColor,
                            onClick = {
                                activeOverlaySection = "how_to"
                                isDrawerOpen = false
                            }
                        )

                        // Menu Option: About
                        DrawerMenuItem(
                            icon = Icons.Outlined.Info,
                            title = "About App",
                            color = textColor,
                            onClick = {
                                activeOverlaySection = "about"
                                isDrawerOpen = false
                            }
                        )

                        // Menu Option: Rate App
                        DrawerMenuItem(
                            icon = Icons.Default.Star,
                            title = "Rate App",
                            color = textColor,
                            onClick = {
                                activeOverlaySection = "rate"
                                isDrawerOpen = false
                            }
                        )

                        // Menu Option: Exit
                        DrawerMenuItem(
                            icon = Icons.Default.ExitToApp,
                            title = "Exit App",
                            color = Color(0xFFEF4444),
                            onClick = {
                                activeOverlaySection = "exit"
                                isDrawerOpen = false
                            }
                        )
                    }

                    // Drawer Footer
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "v2.0.0 Pro Edition",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = subtitleColor
                        )
                        Text(
                            text = "© 2026 Video Linker Inc.",
                            fontSize = 9.sp,
                            color = subtitleColor.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }

        // OVERLAY PAGES & DIALOGS
        when (activeOverlaySection) {
            "how_to" -> {
                HowToUseDialog(
                    isDarkTheme = isDarkTheme,
                    primaryGradient = primaryGradient,
                    textColor = textColor,
                    subtitleColor = subtitleColor,
                    onCopyLink = { sampleLink ->
                        clipboardManager.setText(AnnotatedString(sampleLink))
                        Toast.makeText(context, "Sample link copied!", Toast.LENGTH_SHORT).show()
                    },
                    onDismiss = { activeOverlaySection = null }
                )
            }
            "about" -> {
                AboutDialog(
                    isDarkTheme = isDarkTheme,
                    primaryGradient = primaryGradient,
                    textColor = textColor,
                    subtitleColor = subtitleColor,
                    onDismiss = { activeOverlaySection = null }
                )
            }
            "rate" -> {
                RateAppDialog(
                    isDarkTheme = isDarkTheme,
                    primaryGradient = primaryGradient,
                    textColor = textColor,
                    subtitleColor = subtitleColor,
                    onDismiss = { activeOverlaySection = null }
                )
            }
            "exit" -> {
                ExitConfirmDialog(
                    isDarkTheme = isDarkTheme,
                    textColor = textColor,
                    subtitleColor = subtitleColor,
                    onConfirm = {
                        activeOverlaySection = null
                        (context as? Activity)?.finish()
                    },
                    onDismiss = { activeOverlaySection = null }
                )
            }
        }
    }
}
}

// Custom Drawer Item Builder
@Composable
fun DrawerMenuItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    color: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = color,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = color
        )
    }
}

// 1. HOW TO USE DIALOG WITH ACTIVE COPY LINKS
@Composable
fun HowToUseDialog(
    isDarkTheme: Boolean,
    primaryGradient: Brush,
    textColor: Color,
    subtitleColor: Color,
    onCopyLink: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isDarkTheme) Color(0xFF1E293B) else Color.White
            )
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header with gradient
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(primaryGradient)
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "How to Generate Embeds",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }

                Text(
                    text = "Follow these simple steps to obtain your custom high-speed local video embeds:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = textColor
                )

                // Steps List
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StepItem(
                        number = "1",
                        text = "Find a video on YouTube, Instagram, or TikTok.",
                        isDarkTheme = isDarkTheme
                    )
                    StepItem(
                        number = "2",
                        text = "Tap the 'Share' button in that app and select 'Copy Link'.",
                        isDarkTheme = isDarkTheme
                    )
                    StepItem(
                        number = "3",
                        text = "Paste the link here. The app automatically detects the platform and adjusts the preview layout.",
                        isDarkTheme = isDarkTheme
                    )
                    StepItem(
                        number = "4",
                        text = "Click 'Generate' to obtain ready-to-use HTML code with live scaled-preview.",
                        isDarkTheme = isDarkTheme
                    )
                }

                HorizontalDivider(color = if (isDarkTheme) Color(0xFF451A31) else Color(0xFFFCE7F3))

                // Interactive Test Banners
                Text(
                    text = "Tap any sample link below to copy and test instantly:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SampleLinkRow(
                        platform = "YouTube",
                        url = "https://www.youtube.com/watch?v=aqz-KE-bpKQ",
                        isDarkTheme = isDarkTheme,
                        onCopy = onCopyLink
                    )
                    SampleLinkRow(
                        platform = "Instagram",
                        url = "https://www.instagram.com/reel/DZ-SC3fgvpk/?igsh=MTZ5djRvbnI3b2t4NQ==",
                        isDarkTheme = isDarkTheme,
                        onCopy = onCopyLink
                    )
                    SampleLinkRow(
                        platform = "TikTok",
                        url = "https://vt.tiktok.com/ZSCnLPjtg/",
                        isDarkTheme = isDarkTheme,
                        onCopy = onCopyLink
                    )
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(primaryGradient, shape = RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues()
                ) {
                    Text("Got It", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
fun StepItem(number: String, text: String, isDarkTheme: Boolean) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        Text(
            text = text,
            fontSize = 13.sp,
            color = if (isDarkTheme) Color(0xFFE2E8F0) else Color(0xFF334155)
        )
    }
}

@Composable
fun SampleLinkRow(
    platform: String,
    url: String,
    isDarkTheme: Boolean,
    onCopy: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isDarkTheme) Color(0xFF140C20) else Color(0xFFFFF0F5))
            .clickable { onCopy(url) }
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = platform,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = url,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                color = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)
            )
        }
        Icon(
            imageVector = Icons.Default.ContentCopy,
            contentDescription = "Copy Sample Link",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp)
        )
    }
}

// 2. ABOUT APP DIALOG
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AboutDialog(
    isDarkTheme: Boolean,
    primaryGradient: Brush,
    textColor: Color,
    subtitleColor: Color,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = if (isDarkTheme) Color(0xFF03010C) else Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header with back button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isDarkTheme) Color(0xFF140C20) else Color(0xFFFFF0F5))
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = if (isDarkTheme) Color(0xFFF472B6) else Color(0xFFBE185D)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "About",
                        fontWeight = FontWeight.Black,
                        fontSize = 22.sp,
                        color = textColor
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Image(
                    painter = painterResource(id = R.drawable.img_video_linker_logo_1783334721304),
                    contentDescription = "Video Linker Logo",
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(20.dp)),
                    contentScale = ContentScale.Crop
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Video Linker",
                        fontWeight = FontWeight.Black,
                        fontSize = 24.sp,
                        color = textColor
                    )
                    Text(
                        text = "Professional Edition v2.0.0",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color(0xFFF472B6) else Color(0xFFBE185D)
                    )
                }

                HorizontalDivider(color = if (isDarkTheme) Color(0xFF451A31) else Color(0xFFFCE7F3))

                Text(
                    text = "A modern high-speed tool developed to convert links from standard content distribution networks into standards-compliant HTML5 iframe embed code tags.",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge,
                    color = textColor,
                    lineHeight = 22.sp
                )

                // Privacy/Local Engine Accent Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDarkTheme) Color(0xFF140C20) else Color(0xFFFFF5F7)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = "Secure",
                            tint = Color(0xFF10B981),
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = "100% Offline Client-Side Parsing",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = textColor
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Zero third-party trackers, cloud storage, or external databases used. Completely private.",
                                fontSize = 12.sp,
                                color = subtitleColor,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                // Supported Services Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDarkTheme) Color(0xFF140C20) else Color(0xFFFFF5F7)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Supported Services",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = textColor
                        )
                        
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf("YouTube", "Vimeo", "Dailymotion", "TikTok", "Instagram", "Twitch", "Facebook").forEach { service ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isDarkTheme) Color(0xFF2C1E6A) else Color(0xFFFBCFE8).copy(alpha = 0.5f))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = service,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDarkTheme) Color.White else Color(0xFFBE185D)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .background(primaryGradient, shape = RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues()
                ) {
                    Text("Go Back", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}

// 3. INTERACTIVE RATING DIALOG
@Composable
fun RateAppDialog(
    isDarkTheme: Boolean,
    primaryGradient: Brush,
    textColor: Color,
    subtitleColor: Color,
    onDismiss: () -> Unit
) {
    var rating by remember { mutableStateOf(0) }
    val context = LocalContext.current

    val feedbackMessage = when (rating) {
        0 -> "Tap stars to set rating"
        1 -> "We're sorry! Please tell us how to improve."
        2, 3 -> "Thank you! We will continue to polish features."
        4 -> "Awesome! We appreciate your support."
        5 -> "Stellar! Thank you for the wonderful 5-star support!"
        else -> ""
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isDarkTheme) Color(0xFF1E293B) else Color.White
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Rate App",
                    fontWeight = FontWeight.Black,
                    fontSize = 22.sp,
                    color = textColor
                )

                Text(
                    text = "Enjoying the local high-speed resolution? Let us know your experience!",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                    color = subtitleColor
                )

                // Stars rating bar
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (starIndex in 1..5) {
                        IconButton(
                            onClick = { rating = starIndex }
                        ) {
                            Icon(
                                imageVector = if (starIndex <= rating) Icons.Default.Star else Icons.Outlined.StarBorder,
                                contentDescription = "$starIndex Star",
                                tint = if (starIndex <= rating) Color(0xFFFBBF24) else subtitleColor,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                }

                // Dynamic feedback text
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isDarkTheme) Color(0xFF140C20) else Color(0xFFFFF0F5))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = feedbackMessage,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (rating >= 4) Color(0xFF10B981) else textColor,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text("Later")
                    }

                    val submitButtonModifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .let {
                            if (rating > 0) {
                                it.background(primaryGradient, shape = RoundedCornerShape(12.dp))
                            } else {
                                it
                            }
                        }

                    Button(
                        onClick = {
                            if (rating > 0) {
                                Toast.makeText(
                                    context,
                                    "Submitted: $rating Star Rating. Thank you!",
                                    Toast.LENGTH_SHORT
                                ).show()
                                
                                // Connect to Google Play Store
                                val appPackageName = context.packageName
                                try {
                                    val playStoreIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$appPackageName"))
                                    context.startActivity(playStoreIntent)
                                } catch (e: ActivityNotFoundException) {
                                    val playStoreIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$appPackageName"))
                                    context.startActivity(playStoreIntent)
                                }
                                
                                onDismiss()
                            } else {
                                Toast.makeText(context, "Please choose a rating.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = submitButtonModifier,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (rating > 0) Color.Transparent else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                            contentColor = if (rating > 0) Color.White else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                        ),
                        contentPadding = PaddingValues(),
                        enabled = rating > 0
                    ) {
                        Text("Submit", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// 4. EXIT CONFIRMATION DIALOG
@Composable
fun ExitConfirmDialog(
    isDarkTheme: Boolean,
    textColor: Color,
    subtitleColor: Color,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Exit",
                fontWeight = FontWeight.Black,
                color = textColor
            )
        },
        text = {
            Text(
                text = "Are you sure you want to exit Video Linker?",
                color = subtitleColor
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Exit Now", fontWeight = FontWeight.Bold, color = Color.White)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text("Cancel")
            }
        },
        containerColor = if (isDarkTheme) Color(0xFF0F0B26) else Color.White,
        shape = RoundedCornerShape(20.dp)
    )
}

// Inline helpers for clean syntax
private fun Int.getDp() = this.dp
private fun Int.getWeightForPlatform() = this.toFloat()

@Composable
fun VideoLinkerSplashScreen(
    onDismiss: () -> Unit
) {
    LaunchedEffect(Unit) {
        delay(2500)
        onDismiss()
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // 1. Splash screen background image
        Image(
            painter = painterResource(id = R.drawable.img_video_linker_splash_bg_1783335626687),
            contentDescription = "Splash Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // 2. Subtle Dark overlay to make the logo pop
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
        )

        // 3. Splash Screen Content (Logo and Text)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            // Logo inside a styled glassmorphic Card
            Card(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.2f)),
                colors = CardDefaults.cardColors(
                    containerColor = Color.Black.copy(alpha = 0.6f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                modifier = Modifier
                    .size(140.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_video_linker_logo_1783334721304),
                        contentDescription = "Video Linker App Icon",
                        modifier = Modifier
                            .size(110.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Text section
            Text(
                text = "Video Linker",
                fontWeight = FontWeight.Black,
                fontSize = 32.sp,
                color = Color.White,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Instant Responsive Embeds & Playback",
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.7f),
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(64.dp))

            // Futuristic loading indicator
            CircularProgressIndicator(
                color = Color(0xFFA855F7), // Glowing purple
                strokeWidth = 3.dp,
                modifier = Modifier.size(36.dp)
            )
        }
    }
}

