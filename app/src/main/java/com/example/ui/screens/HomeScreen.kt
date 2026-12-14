package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class DashboardItem(
    val titleEn: String,
    val titleHi: String,
    val subtitleEn: String,
    val subtitleHi: String,
    val icon: ImageVector,
    val route: String,
    val brush: Brush
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    isHindi: Boolean,
    onToggleLanguage: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        DashboardItem(
            "Create AI Video", "AI वीडियो बनाएं",
            "Text/Prompt to full HD video", "प्रॉम्प्ट से पूर्ण वीडियो",
            Icons.Default.VideoLibrary, "text_to_video",
            Brush.linearGradient(listOf(Color(0xFF6366F1), Color(0xFF8B5CF6)))
        ),
        DashboardItem(
            "Generate Story", "कहानी जनrator",
            "AI stories in Hindi & English", "AI कहानियां और स्क्रिप्ट",
            Icons.Default.AutoStories, "story_generator",
            Brush.linearGradient(listOf(Color(0xFFEC4899), Color(0xFFF43F5E)))
        ),
        DashboardItem(
            "Text to Video", "टेक्स्ट से वीडियो",
            "Direct video generation", "डायरेक्ट वीडियो निर्माण",
            Icons.Default.Movie, "text_to_video",
            Brush.linearGradient(listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8)))
        ),
        DashboardItem(
            "Image to Video", "इमेज से वीडियो",
            "Animate photos with AI", "फोटो को एनिमेट करें",
            Icons.Default.Image, "image_to_video",
            Brush.linearGradient(listOf(Color(0xFF10B981), Color(0xFF059669)))
        ),
        DashboardItem(
            "AI Voice", "AI आवाज़",
            "Natural voice-over generator", "प्राकृतिक वॉयस-ओवर",
            Icons.Default.Mic, "ai_voice",
            Brush.linearGradient(listOf(Color(0xFFF59E0B), Color(0xFFD97706)))
        ),
        DashboardItem(
            "My Projects", "मेरे प्रोजेक्ट्स",
            "Saved videos & drafts", "सहेजे गए वीडियो",
            Icons.Default.Folder, "projects",
            Brush.linearGradient(listOf(Color(0xFF8B5CF6), Color(0xFF6D28D9)))
        ),
        DashboardItem(
            "Settings", "सेटिंग्स",
            "API configuration & demo mode", "एप्प सेटिंग्स",
            Icons.Default.Settings, "settings",
            Brush.linearGradient(listOf(Color(0xFF64748B), Color(0xFF475569)))
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFFF43F5E))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isHindi) "एआई वीडियो क्रिएटर" else "AI Video Creator",
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                actions = {
                    TextButton(onClick = onToggleLanguage) {
                        Text(
                            text = if (isHindi) "EN" else "हिन्दी",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            // Hero Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF4F46E5), Color(0xFFEC4899), Color(0xFFF59E0B))
                        )
                    )
                    .clickable { onNavigate("text_to_video") }
                    .padding(20.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Column {
                    Badge(containerColor = Color.White.copy(alpha = 0.2f)) {
                        Text(
                            text = if (isHindi) "✨ संचालित जेमिनी 3.5 AI" else "✨ Powered by Gemini AI",
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isHindi) "सिर्फ एक प्रॉम्प्ट से शानदार AI वीडियो बनाएं" else "Create Stunning AI Videos from a Single Prompt",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isHindi) "हिंदी, अंग्रेजी और हिंग्लिश का समर्थन" else "Supports English, Hindi & Hinglish",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = if (isHindi) "मुख्य विशेषताएं" else "Quick Studio",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(items) { item ->
                    DashboardCard(
                        item = item,
                        isHindi = isHindi,
                        onClick = { onNavigate(item.route) }
                    )
                }
            }
        }
    }
}

@Composable
fun DashboardCard(
    item: DashboardItem,
    isHindi: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(item.brush)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
                Column {
                    Text(
                        text = if (isHindi) item.titleHi else item.titleEn,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = if (isHindi) item.subtitleHi else item.subtitleEn,
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
