package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.viewmodel.VideoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiVoiceScreen(
    viewModel: VideoViewModel,
    isHindi: Boolean,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    var scriptText by remember { mutableStateOf("") }
    var selectedVoice by remember { mutableStateOf("Male - Calm") }
    var speed by remember { mutableStateOf(1.0f) }
    var isPlaying by remember { mutableStateOf(false) }

    val voices = listOf("Male - Calm", "Female - Energetic", "Male - Epic Cinematic", "Female - Soft Storyteller")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isHindi) "AI आवाज़ जनरेटर (AI Voice)" else "AI Voice Generator") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = scriptText,
                onValueChange = { scriptText = it },
                label = { Text(if (isHindi) "वॉयस-ओवर के लिए स्क्रिप्ट दर्ज करें..." else "Enter script for narration...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                shape = RoundedCornerShape(12.dp)
            )

            Text(text = if (isHindi) "आवाज़ का प्रकार (Voice Style)" else "Select Voice Style", fontWeight = FontWeight.Bold)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                voices.forEach { voice ->
                    FilterChip(
                        selected = selectedVoice == voice,
                        onClick = { selectedVoice = voice },
                        label = { Text(voice) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Text(text = if (isHindi) "बोलने की गति (Speed): ${String.format("%.1f", speed)}x" else "Speaking Speed: ${String.format("%.1f", speed)}x", fontWeight = FontWeight.Bold)
            Slider(
                value = speed,
                onValueChange = { speed = it },
                valueRange = 0.5f..2.0f,
                steps = 5
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        isPlaying = !isPlaying
                        Toast.makeText(context, if (isPlaying) "Playing voice preview..." else "Preview stopped", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Icon(if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isPlaying) "Stop" else "Preview")
                }

                Button(
                    onClick = {
                        Toast.makeText(context, "Voice audio downloaded successfully!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Download, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Download")
                }
            }
        }
    }
}
