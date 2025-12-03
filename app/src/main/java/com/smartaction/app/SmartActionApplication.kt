package com.smartaction.app

import android.app.Application

class SmartActionApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        // Initialize any app-wide components here
    }

    override fun onLowMemory() {
        super.onLowMemory()
        // Clear caches if needed
    }
}
