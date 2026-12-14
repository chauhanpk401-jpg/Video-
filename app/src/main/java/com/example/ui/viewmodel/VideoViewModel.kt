package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiVideoRepository
import com.example.ai.SceneItem
import com.example.data.AppDatabase
import com.example.data.ProjectEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class VideoViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val dao = database.videoDao()
    private val aiRepo = AiVideoRepository()

    val projects: StateFlow<List<ProjectEntity>> = dao.getAllProjects()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI States for generation flows
    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _generationMessage = MutableStateFlow("")
    val generationMessage: StateFlow<String> = _generationMessage.asStateFlow()

    // Story Gen State
    private val _storyTitle = MutableStateFlow("")
    val storyTitle: StateFlow<String> = _storyTitle.asStateFlow()

    private val _storyScript = MutableStateFlow("")
    val storyScript: StateFlow<String> = _storyScript.asStateFlow()

    private val _scenesList = MutableStateFlow<List<SceneItem>>(emptyList())
    val scenesList: StateFlow<List<SceneItem>> = _scenesList.asStateFlow()

    // Language preference (English / Hindi)
    private val _isHindiUI = MutableStateFlow(false)
    val isHindiUI: StateFlow<Boolean> = _isHindiUI.asStateFlow()

    fun toggleLanguage() {
        _isHindiUI.value = !_isHindiUI.value
    }

    fun generateStory(topic: String, category: String, language: String, duration: String) {
        viewModelScope.launch {
            _isGenerating.value = true
            _generationMessage.value = if (_isHindiUI.value) "AI कहानी और स्क्रिप्ट बना रहा है..." else "AI is crafting your story & script..."
            
            val result = aiRepo.generateStory(topic, category, language, duration)
            if (result.isSuccess) {
                val pair = result.getOrNull()!!
                _storyTitle.value = pair.first
                _storyScript.value = pair.second
                
                // Also auto-generate scenes
                _generationMessage.value = if (_isHindiUI.value) "AI दृश्यों और संकेतों को विभाजित कर रहा है..." else "Generating scene breakdowns..."
                val scenesResult = aiRepo.generateScenes(pair.second, language)
                if (scenesResult.isSuccess) {
                    _scenesList.value = scenesResult.getOrNull() ?: emptyList()
                }
            } else {
                // Fallback demo story if AI network/key requires setup
                _storyTitle.value = topic.ifBlank { "The Mystery of the Ancient Kingdom" }
                _storyScript.value = "In a realm hidden beyond the mist, a mysterious journey began under starry skies. Discoveries awaited those brave enough to seek the truth."
                _scenesList.value = listOf(
                    SceneItem(1, "Cinematic wide shot of misty ancient kingdom at sunrise, 4k", "In a realm hidden beyond the mist..."),
                    SceneItem(2, "Close up of an ancient magical artifact glowing softly, cinematic lighting", "A mysterious journey began under starry skies."),
                    SceneItem(3, "Hero walking toward glowing temple doors, epic fantasy art style", "Discoveries awaited those brave enough to seek the truth.")
                )
            }
            _isGenerating.value = false
            _generationMessage.value = ""
        }
    }

    fun generateScenesOnly(story: String, language: String) {
        viewModelScope.launch {
            _isGenerating.value = true
            _generationMessage.value = "Generating AI scene breakdown..."
            val result = aiRepo.generateScenes(story, language)
            if (result.isSuccess) {
                _scenesList.value = result.getOrNull() ?: emptyList()
            } else {
                _scenesList.value = listOf(
                    SceneItem(1, "Cinematic prompt for scene 1", "Narration for scene 1"),
                    SceneItem(2, "Cinematic prompt for scene 2", "Narration for scene 2")
                )
            }
            _isGenerating.value = false
            _generationMessage.value = ""
        }
    }

    fun saveProject(
        title: String,
        prompt: String,
        category: String,
        language: String,
        duration: String,
        aspectRatio: String,
        quality: String,
        script: String,
        scenes: List<SceneItem>,
        voiceStyle: String,
        onComplete: (Long) -> Unit
    ) {
        viewModelScope.launch {
            val jsonArray = JSONArray()
            scenes.forEach { scene ->
                val obj = JSONObject().apply {
                    put("sceneNumber", scene.sceneNumber)
                    put("visualPrompt", scene.visualPrompt)
                    put("narration", scene.narration)
                }
                jsonArray.put(obj)
            }

            val entity = ProjectEntity(
                title = title.ifBlank { "AI Video Project" },
                prompt = prompt,
                category = category,
                language = language,
                duration = duration,
                aspectRatio = aspectRatio,
                quality = quality,
                status = "Completed",
                scriptText = script,
                scenesJson = jsonArray.toString(),
                voiceStyle = voiceStyle,
                videoUrl = "android.resource://com.aistudio.aivideocreator.vxyz/drawable/ai_video_icon_1797259068930"
            )
            val id = dao.insertProject(entity)
            onComplete(id)
        }
    }

    fun deleteProject(id: Long) {
        viewModelScope.launch {
            dao.deleteProject(id)
        }
    }

    fun updateProjectTitle(id: Long, newTitle: String) {
        viewModelScope.launch {
            dao.updateTitle(id, newTitle)
        }
    }
}
