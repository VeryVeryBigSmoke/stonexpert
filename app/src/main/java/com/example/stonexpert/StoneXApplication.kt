package com.example.stonexpert

import android.app.Application
import com.cloudinary.android.MediaManager
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class StoneXApplication: Application() {
    override fun onCreate() {
        super.onCreate()
        val config = hashMapOf(
            "cloud_name" to "aagurwnl",
            "api_key" to "217553373172873",
        )
        try {
            MediaManager.init(this, config)
        } catch (_: IllegalStateException) {
            // Already initialized
        }
    }
}
