package com.example.voicelab.ui.reel

import android.Manifest
import android.content.Intent
import android.os.Build
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.FileProvider
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.voicelab.ui.components.GlassCard
import com.example.voicelab.viewmodel.ReelViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReelGeneratorScreen(
    viewModel: ReelViewModel,
    onNavigateBack: () -> Unit,
) {
    val uiState by viewModel.uiState
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    
    val moods = listOf("Cinematic", "Dark motivational", "Peaceful", "Luxury success", "Gym discipline", "Business mindset")
    
    var moodExpanded by remember { mutableStateOf(value = false) }
    var voiceExpanded by remember { mutableStateOf(value = false) }

    LaunchedEffect(Unit) {
        viewModel.refreshVoices()
    }

    // ExoPlayer instance
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_ONE
        }
    }

    // Update player when video file changes
    LaunchedEffect(uiState.generatedVideo) {
        uiState.generatedVideo?.let { file ->
            val mediaItem = MediaItem.fromUri(Uri.fromFile(file))
            exoPlayer.setMediaItem(mediaItem)
            exoPlayer.prepare()
            exoPlayer.play()
        }
    }

    // Release player on dispose
    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { isGranted ->
        if (isGranted) viewModel.downloadReel()
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("Reel Generator") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent,
                ),
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(text = "Reel", style = MaterialTheme.typography.titleMedium)

                    OutlinedTextField(
                        value = uiState.script,
                        onValueChange = { viewModel.onScriptChange(it) },
                        label = { Text("Script") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4,
                        maxLines = 7,
                    )

                    OutlinedTextField(
                        value = uiState.imageDescription,
                        onValueChange = { viewModel.onImageDescriptionChange(it) },
                        label = { Text("Background (optional)") },
                        placeholder = { Text("A lion in the rain…") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 2,
                        leadingIcon = { Icon(Icons.Default.Image, contentDescription = null) },
                    )

                    OutlinedTextField(
                        value = uiState.googleFontCssUrl,
                        onValueChange = { viewModel.onGoogleFontCssUrlChange(it) },
                        label = { Text("Google Font link (optional)") },
                        placeholder = {
                            Text("https://fonts.googleapis.com/css2?family=Inter:wght@400;700&display=swap")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 2,
                        leadingIcon = { Icon(Icons.Default.Link, contentDescription = null) },
                        supportingText = {
                            Text(
                                "Paste the Google Fonts CSS URL, or a direct fonts.gstatic.com .ttf link.",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        },
                    )

                    ExposedDropdownMenuBox(
                        expanded = moodExpanded,
                        onExpandedChange = { moodExpanded = !moodExpanded },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        OutlinedTextField(
                            value = uiState.selectedMood,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Mood") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = moodExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                        )
                        ExposedDropdownMenu(
                            expanded = moodExpanded,
                            onDismissRequest = { moodExpanded = false },
                        ) {
                            moods.forEach { mood ->
                                DropdownMenuItem(
                                    text = { Text(mood) },
                                    onClick = {
                                        viewModel.onMoodChange(mood)
                                        moodExpanded = false
                                    },
                                )
                            }
                        }
                    }

                    ExposedDropdownMenuBox(
                        expanded = voiceExpanded,
                        onExpandedChange = { voiceExpanded = !voiceExpanded },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        OutlinedTextField(
                            value = uiState.selectedVoice,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Voice") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = voiceExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                        )
                        ExposedDropdownMenu(
                            expanded = voiceExpanded,
                            onDismissRequest = { voiceExpanded = false },
                        ) {
                            val voices = if (uiState.voices.isNotEmpty()) uiState.voices else listOf(uiState.selectedVoice)
                            voices.forEach { voice ->
                                DropdownMenuItem(
                                    text = { Text(voice) },
                                    onClick = {
                                        viewModel.onVoiceChange(voice)
                                        voiceExpanded = false
                                    },
                                )
                            }
                        }
                    }

            // Rate and Pitch Adjustments
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Rate Selector
                var rateExpanded by remember { mutableStateOf(value = false) }
                val rates = listOf("-25%", "-20%", "-15%", "-10%", "-5%", "0%", "+5%", "+10%")
                
                ExposedDropdownMenuBox(
                    expanded = rateExpanded,
                    onExpandedChange = { rateExpanded = !rateExpanded },
                    modifier = Modifier.weight(1f),
                ) {
                    OutlinedTextField(
                        value = uiState.rate,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Rate (Speed)") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = rateExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                    )
                    ExposedDropdownMenu(
                        expanded = rateExpanded,
                        onDismissRequest = { rateExpanded = false },
                    ) {
                        rates.forEach { rate ->
                            DropdownMenuItem(
                                text = { Text(rate) },
                                onClick = {
                                    viewModel.onRateChange(rate)
                                    rateExpanded = false
                                }
                            )
                        }
                    }
                }

                // Pitch Selector
                var pitchExpanded by remember { mutableStateOf(value = false) }
                val pitches = listOf("-20Hz", "-15Hz", "-10Hz", "-5Hz", "0Hz", "+5Hz", "+10Hz")

                ExposedDropdownMenuBox(
                    expanded = pitchExpanded,
                    onExpandedChange = { pitchExpanded = !pitchExpanded },
                    modifier = Modifier.weight(1f),
                ) {
                    OutlinedTextField(
                        value = uiState.pitch,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Pitch") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = pitchExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                    )
                    ExposedDropdownMenu(
                        expanded = pitchExpanded,
                        onDismissRequest = { pitchExpanded = false },
                    ) {
                        pitches.forEach { pitch ->
                            DropdownMenuItem(
                                text = { Text(pitch) },
                                onClick = {
                                    viewModel.onPitchChange(pitch)
                                    pitchExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Generate Button
            Button(
                onClick = {
                    viewModel.generateReel()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generating (30-90s)...")
                } else {
                    Icon(Icons.Default.Movie, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generate Reel")
                }
            }
                }
            }

            // Error Display
            uiState.error?.let {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        it,
                        modifier = Modifier.padding(14.dp),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }

            // Download Status
            uiState.downloadStatus?.let {
                Text(it, color = Color(0xFF4CAF50))
                LaunchedEffect(it) {
                    kotlinx.coroutines.delay(3000)
                    viewModel.clearDownloadStatus()
                }
            }

            // Video Player Area
            if (uiState.generatedVideo != null) {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(400.dp),
                ) {
                    AndroidView(
                        factory = { ctx ->
                            PlayerView(ctx).apply {
                                player = exoPlayer
                                useController = true
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // Download
                    Button(
                        onClick = {
                            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                                permissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                            } else {
                                viewModel.downloadReel()
                            }
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Save")
                    }

                    // Share
                    OutlinedButton(
                        onClick = {
                            uiState.generatedVideo?.let { file ->
                                val uri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    file,
                                )
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "video/mp4"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(intent, "Share Reel"))
                            }
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Share")
                    }
                }
            }
        }
    }
}
