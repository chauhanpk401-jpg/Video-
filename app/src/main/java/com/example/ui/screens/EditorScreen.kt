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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.VideoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    projectId: Long,
    viewModel: VideoViewModel,
    isHindi: Boolean,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    var subTitlesEnabled by remember { mutableStateOf(true) }
    var bgmVolume by remember { mutableStateOf(0.3f) }
    var voiceVolume by remember { mutableStateOf(0.9f) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isHindi) "वीडियो संपादक (Video Editor)" else "AI Video Editor") },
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
            // Video Preview Mock Player Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.PlayCircle, contentDescription = "Play", tint = Color.White, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = if (isHindi) "AI वीडियो पूर्वावलोकन (Preview)" else "AI Video Preview Ready", color = Color.White, fontWeight = FontWeight.Bold)
                    if (subTitlesEnabled) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Surface(
                            color = Color.Black.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "✨ Subtitles: In a realm hidden beyond the mist...",
                                color = Color.Yellow,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = if (isHindi) "ऑटो सबटाइटल (Auto Subtitles)" else "Auto Subtitles", fontWeight = FontWeight.Bold)
                Switch(checked = subTitlesEnabled, onCheckedChange = { subTitlesEnabled = it })
            }

            Text(text = if (isHindi) "वॉयस वॉल्यूम (Voice Volume)" else "Voice Volume", fontWeight = FontWeight.Bold)
            Slider(value = voiceVolume, onValueChange = { voiceVolume = it })

            Text(text = if (isHindi) "बैकग्राउंड म्यूजिक वॉल्यूम (BGM Volume)" else "Background Music Volume", fontWeight = FontWeight.Bold)
            Slider(value = bgmVolume, onValueChange = { bgmVolume = it })

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    Toast.makeText(context, "Exporting MP4 video for YouTube Shorts / Reels...", Toast.LENGTH_LONG).show()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
            ) {
                Icon(Icons.Default.Download, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isHindi) "MP4 वीडियो डाउनलोड करें" else "Export & Download MP4", fontWeight = FontWeight.Bold)
            }
        }
    }
}
