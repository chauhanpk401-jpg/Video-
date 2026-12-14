package com.example

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory
import com.example.ui.screens.*
import com.example.ui.viewmodel.VideoViewModel

private const val TAG = "AppCheckInit"
private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }
        if (BuildConfig.DEBUG) {
            val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)
            if (!debugToken.isNullOrEmpty()) {
                val persistenceKey = FirebaseApp.getInstance().persistenceKey
                val prefs = context.getSharedPreferences(
                    "$DEBUG_STORE_PREFIX$persistenceKey",
                    Context.MODE_PRIVATE
                )
                prefs.edit().putString(DEBUG_SECRET_KEY, debugToken).commit()
                Log.d(TAG, "App Check debug secret configured successfully.")
            }
            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
        } else {
            val resId = context.resources.getIdentifier(RECAPTCHA_SITE_KEY_RES, "string", context.packageName)
            if (resId != 0) {
                val siteKey = context.getString(resId)
                if (siteKey.isNotBlank()) {
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                    )
                }
            }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}

class MainActivity : ComponentActivity() {
    private val viewModel: VideoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(viewModel)
                }
            }
        }
    }
}

@Composable
fun AppNavigation(viewModel: VideoViewModel) {
    val navController = rememberNavController()
    val isHindi by viewModel.isHindiUI.collectAsState()

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                isHindi = isHindi,
                onToggleLanguage = { viewModel.toggleLanguage() },
                onNavigate = { route -> navController.navigate(route) }
            )
        }
        composable("story_generator") {
            StoryGeneratorScreen(
                viewModel = viewModel,
                isHindi = isHindi,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToVideo = { navController.navigate("text_to_video") }
            )
        }
        composable("text_to_video") {
            TextToVideoScreen(
                viewModel = viewModel,
                isHindi = isHindi,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEditor = { projectId -> navController.navigate("editor/$projectId") }
            )
        }
        composable("image_to_video") {
            ImageToVideoScreen(
                viewModel = viewModel,
                isHindi = isHindi,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEditor = { projectId -> navController.navigate("editor/$projectId") }
            )
        }
        composable("ai_voice") {
            AiVoiceScreen(
                viewModel = viewModel,
                isHindi = isHindi,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("projects") {
            ProjectsScreen(
                viewModel = viewModel,
                isHindi = isHindi,
                onNavigateBack = { navController.popBackStack() },
                onOpenEditor = { projectId -> navController.navigate("editor/$projectId") }
            )
        }
        composable(
            route = "editor/{projectId}",
            arguments = listOf(navArgument("projectId") { type = NavType.LongType })
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getLong("projectId") ?: 0L
            EditorScreen(
                projectId = projectId,
                viewModel = viewModel,
                isHindi = isHindi,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("settings") {
            SettingsScreen(
                viewModel = viewModel,
                isHindi = isHindi,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
