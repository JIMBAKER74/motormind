package com.sirisdevelopment.motormind.kmp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sirisdevelopment.motormind.ui.MotormindScreen
import java.io.File

/** The model file the app looks for in its external files folder. */
private const val MODEL_FILE = "gemma-4-E2B-it.litertlm"

/**
 * The Android host. The model is gemma-4-E2B-it.litertlm in the app's
 * external files folder (/sdcard/Android/data/<package>/files), where adb can
 * push it without a second copy; there is no in-app download yet.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val dir = getExternalFilesDir(null) ?: filesDir
        val model = File(dir, MODEL_FILE).absolutePath
        setContent { MotormindScreen(modelPath = model, cacheDir = cacheDir.absolutePath) }
    }
}
