# Quick Start Guide

Get SmartAction running in 5 minutes.

## Prerequisites

- Android Studio Hedgehog (2023.1.1) or later
- JDK 17
- Android SDK with API 34
- Android device or emulator (API 26+)

## Step 1: Clone & Open

```bash
git clone https://github.com/yourusername/SmartAction.git
cd SmartAction
```

Open the project in Android Studio.

## Step 2: Configure Model URL

⚠️ **Important**: You need to configure the model download URL.

Open: `app/src/main/java/com/smartaction/app/data/repository/ModelRepositoryImpl.kt`

Replace the MODEL_URL with your actual URL:

```kotlin
private const val MODEL_URL = "YOUR_MODEL_URL_HERE"
```

### Getting the Model:

**Option A: Kaggle (Recommended)**
1. Go to [Kaggle Gemma Models](https://www.kaggle.com/models/google/gemma/tfLite/gemma-2b-it-gpu-int4)
2. Download `gemma-2b-it-gpu-int4.bin`
3. Upload to your cloud storage (Google Drive, Dropbox, etc.)
4. Get a direct download link
5. Use that link as MODEL_URL

**Option B: Local Testing**
1. Download the model file
2. Place it in your device's Downloads folder
3. Modify `ModelRepositoryImpl` to copy from Downloads instead of downloading

**Option C: Skip Download (For Testing)**
1. Comment out the download check in `MainViewModel`
2. Mock the inference responses for UI testing

## Step 3: Sync Gradle

Android Studio should automatically sync. If not:
- Click "Sync Now" in the banner
- Or: File → Sync Project with Gradle Files

Wait for dependencies to download (~2-3 minutes first time).

## Step 4: Build & Run

### Debug Build:
1. Connect Android device or start emulator
2. Click the green "Run" button (▶️)
3. Select your device
4. Wait for build and installation

### Or via command line:
```bash
./gradlew installDebug
```

## Step 5: First Run Setup

1. App opens to MainActivity
2. Shows "Model needs to be downloaded"
3. Tap "Download Model"
4. Wait for download (~1.5GB, takes 5-10 minutes on WiFi)
5. Once complete, shows "✓ Ready!"

## Step 6: Test ProcessText

1. Open Chrome (or any app)
2. Navigate to a webpage
3. Long-press to select text:
   - Try: "Eiffel Tower Paris" (should classify as Navigation)
   - Try: "buy iPhone 15" (should classify as Shopping)
   - Try: "kotlin coroutines tutorial" (should classify as Coding)
4. Tap the three dots (⋮) or "More"
5. Select "SmartAction"
6. Bottom sheet appears with classification
7. Tap the action button to execute

## Troubleshooting

### Build Fails

**Error: "SDK location not found"**
```bash
# Create local.properties
echo "sdk.dir=/path/to/Android/Sdk" > local.properties
```

**Error: "Unsupported Java version"**
- Ensure JDK 17 is installed
- File → Project Structure → SDK Location → JDK location

**Error: "Failed to resolve: com.google.mediapipe"**
- Check internet connection
- File → Invalidate Caches → Invalidate and Restart

### Runtime Issues

**App crashes on launch**
- Check Logcat for errors
- Ensure minSdk 26+ device
- Try: Build → Clean Project → Rebuild Project

**ProcessText doesn't appear**
- Verify app is installed
- Try restarting device
- Check AndroidManifest.xml has correct intent filter

**Model download fails**
- Check internet connection
- Verify MODEL_URL is accessible
- Check device storage (need 2GB+ free)
- Try downloading model manually and placing in app storage

**Inference is slow**
- First inference is always slower (model loading)
- Use a device with GPU support
- Ensure sufficient RAM (4GB+)
- Try release build for better performance

### Testing Without Model

For UI testing without downloading the model:

1. Comment out model check in `MainViewModel.kt`:
```kotlin
init {
    // checkModelStatus()
    _uiState.value = MainUiState.Ready
}
```

2. Mock inference in `InferenceRepositoryImpl.kt`:
```kotlin
override suspend fun classifyText(text: String): Result<ClassificationResult> {
    delay(500) // Simulate inference
    return Result.success(
        ClassificationResult(
            category = IntentCategory.GENERAL,
            originalText = text,
            inferenceTimeMs = 500
        )
    )
}
```

## Development Workflow

### Making Changes:
1. Edit code
2. Build → Make Project (Ctrl+F9)
3. Run app (Shift+F10)

### Running Tests:
```bash
# Unit tests
./gradlew test

# See results
open app/build/reports/tests/testDebugUnitTest/index.html
```

### Checking Code:
```bash
# Lint check
./gradlew lint

# See results
open app/build/reports/lint-results.html
```

### Building Release:
```bash
# Create release APK
./gradlew assembleRelease

# Output: app/build/outputs/apk/release/app-release-unsigned.apk
```

## Next Steps

### For Development:
1. Read `ARCHITECTURE.md` to understand the codebase
2. Check `PROJECT_STRUCTURE.md` for file organization
3. Review `SETUP.md` for detailed configuration

### For Interview Prep:
1. Read `INTERVIEW_TALKING_POINTS.md`
2. Review `GOOGLE_STANDARDS.md`
3. Practice explaining the architecture

### For Production:
1. Create signing key
2. Configure signing in build.gradle.kts
3. Test on multiple devices
4. Prepare Play Store listing
5. Add privacy policy

## Useful Commands

```bash
# Clean build
./gradlew clean

# Debug build
./gradlew assembleDebug

# Release build
./gradlew assembleRelease

# Install on device
./gradlew installDebug

# Run tests
./gradlew test

# Lint check
./gradlew lint

# List tasks
./gradlew tasks
```

## IDE Tips

### Android Studio Shortcuts:
- **Ctrl+N**: Find class
- **Ctrl+Shift+N**: Find file
- **Ctrl+Alt+L**: Format code
- **Shift+F10**: Run app
- **Shift+F9**: Debug app
- **Alt+Enter**: Quick fix

### Useful Views:
- **Logcat**: View logs (Alt+6)
- **Build**: Build output (Alt+4)
- **Run**: Run output (Alt+4)
- **Project**: File tree (Alt+1)

## Getting Help

### Resources:
- [Android Documentation](https://developer.android.com)
- [Kotlin Documentation](https://kotlinlang.org/docs)
- [MediaPipe Documentation](https://developers.google.com/mediapipe)
- [Material Design](https://m3.material.io)

### Common Issues:
- Check `SETUP.md` for detailed troubleshooting
- Review Logcat for error messages
- Ensure all prerequisites are installed
- Try "Invalidate Caches and Restart"

## Success Checklist

- [ ] Project opens in Android Studio
- [ ] Gradle sync completes
- [ ] App builds successfully
- [ ] App installs on device
- [ ] MainActivity shows download screen
- [ ] Model downloads (or mocked)
- [ ] ProcessText appears in text selection menu
- [ ] Bottom sheet shows classification
- [ ] Action button launches correct app
- [ ] Tests run successfully

## You're Ready! 🚀

Your SmartAction app should now be running. Try selecting different types of text to see the AI classification in action.

For questions or issues, refer to the detailed documentation in the other markdown files.
