package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.VideoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoryGeneratorScreen(
    viewModel: VideoViewModel,
    isHindi: Boolean,
    onNavigateBack: () -> Unit,
    onNavigateToVideo: () -> Unit
) {
    val context = LocalContext.current
    var topic by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Mystery") }
    var selectedLang by remember { mutableStateOf(if (isHindi) "Hindi" else "English") }
    var selectedDuration by remember { mutableStateOf("60s") }

    val categories = listOf("Mystery", "Suspense", "Horror", "Emotional", "Comedy", "Educational", "Science Facts", "Motivational")
    val languages = listOf("English", "Hindi", "Hinglish")
    val durations = listOf("15s", "30s", "60s", "2m", "5m")

    val isGenerating by viewModel.isGenerating.collectAsState()
    val generationMessage by viewModel.generationMessage.collectAsState()
    val storyTitle by viewModel.storyTitle.collectAsState()
    val storyScript by viewModel.storyScript.collectAsState()
    val scenes by viewModel.scenesList.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isHindi) "AI कहानी जनरेटर" else "AI Story Generator") },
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
                value = topic,
                onValueChange = { topic = it },
                label = { Text(if (isHindi) "विषय या विचार दर्ज करें..." else "Enter topic or core idea...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                maxLines = 3
            )

            // Category Selection
            Text(text = if (isHindi) "श्रेणी चुनें (Category)" else "Select Category", fontWeight = FontWeight.Bold)
            ScrollableRow(
                items = categories,
                selectedItem = selectedCategory,
                onSelect = { selectedCategory = it }
            )

            // Language Selection
            Text(text = if (isHindi) "भाषा (Language)" else "Language", fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                languages.forEach { lang ->
                    FilterChip(
                        selected = selectedLang == lang,
                        onClick = { selectedLang = lang },
                        label = { Text(lang) }
                    )
                }
            }

            // Duration Selection
            Text(text = if (isHindi) "वीडिओ अवधि (Duration)" else "Video Duration", fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                durations.forEach { dur ->
                    FilterChip(
                        selected = selectedDuration == dur,
                        onClick = { selectedDuration = dur },
                        label = { Text(dur) }
                    )
                }
            }

            Button(
                onClick = {
                    viewModel.generateStory(topic, selectedCategory, selectedLang, selectedDuration)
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
                    Text(if (isHindi) "AI कहानी और स्क्रिप्ट बनाएं" else "Generate Story & Script")
                }
            }

            if (storyTitle.isNotBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = storyTitle, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            IconButton(onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("AI Script", storyScript)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "Script copied to clipboard!", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy Script")
                            }
                        }
                        Divider()
                        Text(text = storyScript, fontSize = 14.sp)
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                viewModel.saveProject(
                                    title = storyTitle,
                                    prompt = topic,
                                    category = selectedCategory,
                                    language = selectedLang,
                                    duration = selectedDuration,
                                    aspectRatio = "9:16",
                                    quality = "HD",
                                    script = storyScript,
                                    scenes = scenes,
                                    voiceStyle = "Male - Calm"
                                ) { _ ->
                                    Toast.makeText(context, "Project saved successfully!", Toast.LENGTH_SHORT).show()
                                    onNavigateToVideo()
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Default.MovieCreation, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isHindi) "इस कहानी से वीडियो बनाएं" else "Create Video from Story")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ScrollableRow(items: List<String>, selectedItem: String, onSelect: (String) -> Unit) {
    androidx.compose.foundation.lazy.LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items.size) { index ->
            val item = items[index]
            FilterChip(
                selected = selectedItem == item,
                onClick = { onSelect(item) },
                label = { Text(item) }
            )
        }
    }
}
