package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.viewmodel.VideoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextToVideoScreen(
    viewModel: VideoViewModel,
    isHindi: Boolean,
    onNavigateBack: () -> Unit,
    onNavigateToEditor: (Long) -> Unit
) {
    val context = LocalContext.current
    var prompt by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("30s") }
    var aspectRatio by remember { mutableStateOf("9:16") }
    var quality by remember { mutableStateOf("HD") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        selectedImageUri = uri
    }

    val durations = listOf("15s", "30s", "60s", "2m", "5m")
    val aspectRatios = listOf("9:16", "16:9", "1:1")
    val qualities = listOf("Standard", "HD", "4K")

    val isGenerating by viewModel.isGenerating.collectAsState()
    val generationMessage by viewModel.generationMessage.collectAsState()
    val scenes by viewModel.scenesList.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isHindi) "टेक्स्ट से वीडियो (Text to Video)" else "Text to Video Creator") },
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
                value = prompt,
                onValueChange = { prompt = it },
                label = { Text(if (isHindi) "वीडियो प्रॉम्प्ट या कहानी दर्ज करें..." else "Enter video script, story or prompt...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
                shape = RoundedCornerShape(12.dp)
            )

            // Optional Image Upload
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isHindi) "वैकल्पिक संदर्भ छवि (Optional Image):" else "Optional Image Reference:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                OutlinedButton(
                    onClick = {
                        imagePickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                ) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isHindi) "तस्वीर चुनें" else "Pick Image")
                }
            }

            if (selectedImageUri != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(8.dp))
                ) {
                    AsyncImage(
                        model = selectedImageUri,
                        contentDescription = "Selected reference image",
                        modifier = Modifier.fillMaxSize()
                    )
                    IconButton(
                        onClick = { selectedImageUri = null },
                        modifier = Modifier.align(Alignment.TopEnd)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Remove", tint = Color.Red)
                    }
                }
            }

            // Duration
            Text(text = if (isHindi) "वीडियो अवधि (Duration)" else "Video Duration", fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                durations.forEach { dur ->
                    FilterChip(
                        selected = duration == dur,
                        onClick = { duration = dur },
                        label = { Text(dur) }
                    )
                }
            }

            // Aspect Ratio
            Text(text = if (isHindi) "आस्पेक्ट रेशियो (Aspect Ratio)" else "Aspect Ratio", fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                aspectRatios.forEach { ratio ->
                    FilterChip(
                        selected = aspectRatio == ratio,
                        onClick = { aspectRatio = ratio },
                        label = { Text(ratio) }
                    )
                }
            }

            // Quality
            Text(text = if (isHindi) "वीडियो क्वालिटी (Quality)" else "Video Quality", fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                qualities.forEach { q ->
                    FilterChip(
                        selected = quality == q,
                        onClick = { quality = q },
                        label = { Text(q) }
                    )
                }
            }

            Button(
                onClick = {
                    viewModel.generateScenesOnly(prompt.ifBlank { "Cinematic AI video scene" }, if (isHindi) "Hindi" else "English")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = !isGenerating
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(generationMessage)
                } else {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isHindi) "ऑटो सीन जनरेट करें" else "Generate Automatic Scenes")
                }
            }

            if (scenes.isNotEmpty()) {
                Text(text = if (isHindi) "स्वचालित दृश्य (Scenes Breakdown)" else "Generated Scenes Breakdown", fontWeight = FontWeight.Bold)
                scenes.forEach { scene ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = "Scene ${scene.sceneNumber}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(text = "Prompt: ${scene.visualPrompt}", fontSize = 13.sp)
                            Text(text = "Narration: ${scene.narration}", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }

                Button(
                    onClick = {
                        viewModel.saveProject(
                            title = prompt.take(30).ifBlank { "AI Video Project" },
                            prompt = prompt,
                            category = "Text to Video",
                            language = if (isHindi) "Hindi" else "English",
                            duration = duration,
                            aspectRatio = aspectRatio,
                            quality = quality,
                            script = prompt,
                            scenes = scenes,
                            voiceStyle = "Professional"
                        ) { id: Long ->
                            Toast.makeText(context, "Video generated & saved!", Toast.LENGTH_SHORT).show()
                            onNavigateToEditor(id)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Done, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isHindi) "वीडियो फाइनल करें और सेव करें" else "Finalize & Export Video", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
