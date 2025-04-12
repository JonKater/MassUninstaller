package com.batchuninstaller

import android.graphics.drawable.Drawable

/**
 * Data class to store application information
 *
 * @param name The display name of the application
 * @param packageName The package identifier of the application
 * @param icon The application icon drawable
 * @param size The size of the application in bytes
 * @param installDate The timestamp when the app was installed
 */
data class AppInfo(
    val name: String,
    val packageName: String,
    val icon: Drawable,
    val size: Long = 0,
    val installDate: Long = 0
)
