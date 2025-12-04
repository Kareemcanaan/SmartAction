package com.smartaction.app

/**
 * Test application that can be used to inject fake dependencies
 * This allows testing without the 1.5GB AI model
 */
class TestApplication : SmartActionApplication() {
    
    override fun onCreate() {
        super.onCreate()
        // Test application initialization
        // Fake repositories will be injected via TestViewModelFactory
    }
}
