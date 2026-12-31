package com.sirisdevelopment.motormind.ui

import androidx.compose.ui.window.ComposeUIViewController
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSProcessInfo
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.NSUserDomainMask
import platform.UIKit.UIViewController

/** The model file the app looks for in its Documents folder. */
private const val MODEL_FILE = "gemma-4-E2B-it.litertlm"

/**
 * The SwiftUI host's view controller. The model is the file named by the
 * MOTORMIND_MODEL environment variable (the simulator, which reads the Mac's
 * disk), else gemma-4-E2B-it.litertlm in the app's Documents folder (a device,
 * where it is copied or downloaded).
 */
fun MainViewController(): UIViewController {
    val fromEnv = NSProcessInfo.processInfo.environment["MOTORMIND_MODEL"] as String?
    val documents = NSFileManager.defaultManager
        .URLsForDirectory(NSDocumentDirectory, NSUserDomainMask)
        .firstOrNull() as NSURL?
    val path = fromEnv ?: "${documents?.path}/$MODEL_FILE"
    return ComposeUIViewController { MotormindScreen(modelPath = path, cacheDir = NSTemporaryDirectory()) }
}
