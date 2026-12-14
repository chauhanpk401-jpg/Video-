package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val prompt: String,
    val category: String,
    val language: String, // "English", "Hindi", "Hinglish"
    val duration: String, // "15s", "30s", "60s", "2m", "5m"
    val aspectRatio: String, // "9:16", "16:9", "1:1"
    val quality: String, // "Standard", "HD", "4K"
    val status: String, // "Draft", "Generating", "Completed"
    val scriptText: String,
    val scenesJson: String, // JSON list of scenes
    val voiceStyle: String, // "Male - Calm", "Female - Energetic", etc.
    val videoUrl: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
