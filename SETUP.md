# Setup Guide

## Quick Start

### 1. Model URL Configuration
The Gemma 2B model needs to be downloaded on first run. Update the model URL in:
`app/src/main/java/com/smartaction/app/data/repository/ModelRepositoryImpl.kt`

```kotlin
private const val MODEL_URL = "YOUR_MODEL_URL_HERE"
```

**Getting the Model:**
- Option 1: Download from [Kaggle Models](https://www.kaggle.com/models/google/gemma/tfLite/gemma-2b-it-gpu-int4)
- Option 2: Host on your own server/cloud storage
- Option 3: Use Google Cloud Storage bucket

### 2. Icon Setup
Replace the default launcher icons:
- `app/src/main/res/mipmap-hdpi/ic_launcher.png` (72x72)
- `app/src/main/res/mipmap-mdpi/ic_launcher.png` (48x48)
- `app/src/main/res/mipmap-xhdpi/ic_launcher.png` (96x96)
- `app/src/main/res/mipmap-xxhdpi/ic_launcher.png` (144x144)
- `app/src/main/res/mipmap-xxxhdpi/ic_launcher.png` (192x192)

Use Android Studio's Image Asset tool: Right-click `res` → New → Image Asset

### 3. Build & Run

```bash
# Debug build
./gradlew assembleDebug

# Release build (requires signing)
./gradlew assembleRelease

# Install on connected device
./gradlew installDebug
```

### 4. Testing ProcessText Integration

1. Install the app
2. Open Chrome or any text app
3. Select some text (e.g., "pizza near me")
4. Tap the three dots or "More" option
5. Select "SmartAction"
6. The bottom sheet should appear with classification

## Model Download Notes

### First Run Experience
- User opens the app
- Sees "Download Model" button
- Downloads ~1.5GB model (one-time)
- Model saved to app's private storage
- Ready to use

### Alternative: Pre-bundled Model
If you want to bundle the model (not recommended due to size):
1. Place `gemma-2b-it-gpu-int4.bin` in `app/src/main/assets/`
2. Update `ModelRepositoryImpl` to copy from assets to files dir
3. APK will be ~1.5GB larger

## Privacy Check Testing

Test with these strings:
- Credit Card: "4532 1234 5678 9010"
- SSN: "123-45-6789"
- Normal: "best pizza restaurants"

The app should block processing for sensitive data.

## Performance Optimization

### For Better Inference Speed:
1. Use a device with GPU support
2. Ensure sufficient RAM (4GB+)
3. Close background apps during testing
4. Use release build (ProGuard optimizations)

### Cache Testing:
1. Process text once
2. Process same text again
3. Second time should show "⚡ From cache"

## Troubleshooting

### Model Download Fails
- Check internet connection
- Verify MODEL_URL is accessible
- Check storage space (need ~2GB free)

### Inference Slow
- First inference is always slower (model loading)
- Subsequent inferences should be faster
- Check device specs (older devices may struggle)

### ProcessText Not Appearing
- Verify app is installed
- Check AndroidManifest.xml has correct intent filter
- Try restarting the device
- Some apps don't support ProcessText (rare)

## Google Play Store Preparation

### Before Publishing:
1. Update `versionCode` and `versionName` in `build.gradle.kts`
2. Create signing key: `keytool -genkey -v -keystore smartaction.jks ...`
3. Configure signing in `build.gradle.kts`
4. Test release build thoroughly
5. Prepare store listing (screenshots, description)
6. Add privacy policy URL
7. Complete Google Play Console setup

### Store Listing Highlights:
- Privacy-first (100% on-device)
- No internet required after setup
- Material Design 3
- Supports all apps with text selection
- Fast inference (<1s)

## Development Tips

### Debugging Inference:
Add logs in `InferenceRepositoryImpl.kt`:
```kotlin
Log.d("SmartAction", "Prompt: $prompt")
Log.d("SmartAction", "Response: $response")
Log.d("SmartAction", "Time: ${inferenceTime}ms")
```

### Testing Different Categories:
- Navigation: "Eiffel Tower", "123 Main St"
- Shopping: "buy iPhone 15", "Nike shoes"
- Coding: "kotlin coroutines", "git merge conflict"
- General: "weather today", "news"

### UI Customization:
- Colors: `app/src/main/res/values/colors.xml`
- Themes: `app/src/main/res/values/themes.xml`
- Strings: `app/src/main/res/values/strings.xml`
- Layouts: `app/src/main/res/layout/`

## Next Steps

1. Test on multiple devices
2. Gather user feedback
3. Optimize prompt engineering
4. Add more intent categories
5. Implement analytics (privacy-preserving)
6. Add unit tests
7. Prepare for Play Store submission
