package com.example.voicelab.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.voicelab.ui.components.GlassCard
import com.example.voicelab.viewmodel.VoiceUiState
import com.example.voicelab.viewmodel.VoiceViewModel

@Composable
fun HomeScreen(
    viewModel: VoiceViewModel,
    onNavigateToSettings: () -> Unit,
    onNavigateToReelGenerator: () -> Unit,
) {
    val uiState by viewModel.uiState

    LaunchedEffect(Unit) {
        viewModel.refreshCloneVoices()
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { isGranted: Boolean ->
        if (isGranted) {
            viewModel.downloadAudio()
        }
    }
    
    HomeScreenContent(
        uiState = uiState,
        onTextChange = { viewModel.onTextChange(it) },
        onToggleMode = {
            viewModel.toggleMode(it)
            if (it) viewModel.refreshCloneVoices()
        },
        onVoiceChange = { viewModel.onVoiceChange(it) },
        onSpeakerIdChange = { viewModel.onSpeakerIdChange(it) },
        onGenerate = { viewModel.generateAudio() },
        onPlay = { viewModel.audioPlayer.play() },
        onPause = { viewModel.audioPlayer.pause() },
        onStop = { viewModel.audioPlayer.stop() },
        onDownload = {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                launcher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            } else {
                viewModel.downloadAudio()
            }
        },
        onNavigateToSettings = onNavigateToSettings,
        onNavigateToReelGenerator = onNavigateToReelGenerator,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeScreenContent(
    uiState: VoiceUiState,
    onTextChange: (String) -> Unit,
    onToggleMode: (Boolean) -> Unit,
    onVoiceChange: (String) -> Unit,
    onSpeakerIdChange: (String) -> Unit,
    onGenerate: () -> Unit,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onStop: () -> Unit,
    onDownload: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToReelGenerator: () -> Unit,
) {
    val voices = listOf("en-US-GuyNeural", "en-US-JennyNeural", "en-GB-SoniaNeural")
    var expanded by remember { mutableStateOf(value = false) }
    var cloneExpanded by remember { mutableStateOf(value = false) }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("VoiceLab") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent,
                ),
                actions = {
                    IconButton(onClick = onNavigateToReelGenerator) {
                        Icon(Icons.Default.Movie, contentDescription = "Reel Generator")
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Text",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                    )
                    OutlinedTextField(
                        value = uiState.text,
                        onValueChange = onTextChange,
                        label = { Text("What should I say?") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 10,
                        singleLine = false,
                    )

                    Text(
                        text = "Mode",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = !uiState.isVoiceCloneMode,
                            onClick = { onToggleMode(false) },
                            label = { Text("Standard") },
                        )
                        FilterChip(
                            selected = uiState.isVoiceCloneMode,
                            onClick = { onToggleMode(true) },
                            label = { Text("Clone") },
                        )
                    }

                    if (!uiState.isVoiceCloneMode) {
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            OutlinedTextField(
                                value = uiState.selectedVoice,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Voice") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                modifier = Modifier.menuAnchor().fillMaxWidth(),
                            )
                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false },
                            ) {
                                voices.forEach { voice ->
                                    DropdownMenuItem(
                                        text = { Text(voice) },
                                        onClick = {
                                            onVoiceChange(voice)
                                            expanded = false
                                        },
                                    )
                                }
                            }
                        }
                    } else {
                        if (uiState.cloneVoices.isNotEmpty()) {
                            ExposedDropdownMenuBox(
                                expanded = cloneExpanded,
                                onExpandedChange = { cloneExpanded = !cloneExpanded },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                OutlinedTextField(
                                    value = uiState.speakerId,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Clone voice") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = cloneExpanded) },
                                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                                )
                                ExposedDropdownMenu(
                                    expanded = cloneExpanded,
                                    onDismissRequest = { cloneExpanded = false },
                                ) {
                                    uiState.cloneVoices.forEach { v ->
                                        DropdownMenuItem(
                                            text = { Text(v) },
                                            onClick = {
                                                onSpeakerIdChange(v)
                                                cloneExpanded = false
                                            },
                                        )
                                    }
                                }
                            }
                        } else {
                            OutlinedTextField(
                                value = uiState.speakerId,
                                onValueChange = onSpeakerIdChange,
                                label = { Text("Clone voice id (e.g. en-US-ChristopherNeural)") },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }

                    Button(
                        onClick = onGenerate,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !uiState.isLoading,
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp,
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Generating…")
                        } else {
                            Text("Generate")
                        }
                    }
                }
            }

            // Error Message
            uiState.error?.let {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = it,
                        modifier = Modifier.padding(14.dp),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            // Download Success Message
            uiState.downloadStatus?.let {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = it,
                        modifier = Modifier.padding(14.dp),
                        color = Color(0xFF4CAF50),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            // Audio Player Controls
            if (uiState.generatedFile != null) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = when {
                                uiState.isPlaying -> "Playing Audio..."
                                uiState.isEnded -> "Playback Finished"
                                else -> "Audio Ready"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            FilledIconButton(
                                onClick = { if (uiState.isPlaying) onPause() else onPlay() },
                                modifier = Modifier.weight(1f),
                            ) {
                                when {
                                    uiState.isPlaying -> Icon(Icons.Default.Pause, contentDescription = "Pause")
                                    uiState.isEnded -> Icon(Icons.Default.Refresh, contentDescription = "Replay")
                                    else -> Icon(Icons.Default.PlayArrow, contentDescription = "Play")
                                }
                            }
                            OutlinedIconButton(
                                onClick = onDownload,
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Default.Download, contentDescription = "Download")
                            }
                            OutlinedIconButton(
                                onClick = onStop,
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Default.Stop, contentDescription = "Stop")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    MaterialTheme {
        HomeScreenContent(
            uiState = VoiceUiState(text = "Hello, welcome to VoiceLab!"),
            onTextChange = {},
            onToggleMode = {},
            onVoiceChange = {},
            onSpeakerIdChange = {},
            onGenerate = {},
            onPlay = {},
            onPause = {},
            onStop = {},
            onDownload = {},
            onNavigateToSettings = {},
        ) {
            // onNavigateToReelGenerator
        }
    }
}
