package com.example.ai

import android.util.Log
import com.example.BuildConfig
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "AiVideoRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

class AiVideoRepository {

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        createModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun generateStory(topic: String, category: String, language: String, duration: String): Result<Pair<String, String>> {
        return try {
            val prompt = """
                You are an expert AI Video scriptwriter and storyteller.
                Create an engaging story and voice-over script for a video.
                Topic: $topic
                Category: $category
                Language: $language (Support natural phrasing in $language)
                Target Duration: $duration
                
                Provide the output strictly in JSON format with two keys:
                - "title": A catchy video title
                - "script": The full voice-over narration script structured for narration.
            """.trimIndent()

            val rawJson = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }

            val cleanedJson = rawJson.trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
            val json = JSONObject(cleanedJson)
            val title = json.optString("title", topic)
            val script = json.optString("script", topic)
            Result.success(Pair(title, script))
        } catch (e: Exception) {
            Log.e(TAG, "Failed to generate story via AI", e)
            Result.failure(e)
        }
    }

    suspend fun generateScenes(storyText: String, language: String): Result<List<SceneItem>> {
        return try {
            val prompt = """
                Divide the following story into 4 to 6 sequential visual scenes for an AI video maker.
                For each scene, provide:
                1. Scene number (1, 2, 3...)
                2. Visual AI video prompt (detailed prompt describing characters, style, lighting, cinematic action in English for AI video rendering)
                3. Narration text for that scene (in $language)
                
                Provide the output strictly as a JSON array of objects with keys: "sceneNumber" (integer), "visualPrompt" (string), "narration" (string).
                Story:
                $storyText
            """.trimIndent()

            val rawJson = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }

            val cleanedJson = rawJson.trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
            val jsonArray = JSONArray(cleanedJson)
            val scenes = mutableListOf<SceneItem>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                scenes.add(
                    SceneItem(
                        sceneNumber = obj.optInt("sceneNumber", i + 1),
                        visualPrompt = obj.optString("visualPrompt", "Cinematic shot ${i + 1}"),
                        narration = obj.optString("narration", "")
                    )
                )
            }
            Result.success(scenes)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to generate scenes via AI", e)
            Result.failure(e)
        }
    }
}

data class SceneItem(
    val sceneNumber: Int,
    val visualPrompt: String,
    val narration: String
)
