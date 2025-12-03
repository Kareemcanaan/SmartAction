# SmartAction - Privacy-First AI Text Actions

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-blue.svg)](https://kotlinlang.org)
[![API](https://img.shields.io/badge/API-26%2B-brightgreen.svg)](https://android-arsenal.com/api?level=26)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

A privacy-first Android system tool that intercepts text selection from any app and uses on-device GenAI to predict and execute user intent.

> **Built for Google Role Application** - Demonstrates Android development expertise, ML integration, privacy-first design, and modern architecture patterns.

## 🎯 Features

### Phase 1: MVP
- **ProcessText Integration**: Appears in the "More" menu when selecting text in any app
- **On-Device AI**: Uses MediaPipe with Gemma 2B (int4 quantized) for fast, private inference
- **Intent Classification**: Automatically categorizes text into Navigation, Shopping, Coding, or General
- **Smart Actions**: 
  - Navigation → Open in Google Maps
  - Shopping → Search on Amazon
  - Coding → Search Stack Overflow
  - General → Web Search

### Phase 2: Google Polish
- **Performance Optimization**: Result caching for sub-second responses
- **Privacy Protection**: Detects and blocks processing of sensitive data (credit cards, SSN)
- **Smart Model Management**: Downloads model on first run (not bundled in APK)
- **Latency Indicators**: Visual feedback for inference time

## 🏗️ Architecture

### Clean Architecture + MVVM
```
presentation/     # UI Layer (Activities, ViewModels, Bottom Sheets)
├── main/
└── processtext/

domain/          # Business Logic (Use Cases, Models)
├── model/
├── repository/
└── usecase/

data/            # Data Layer (Repository Implementations, Cache)
├── cache/
└── repository/

di/              # Dependency Injection
```

### Tech Stack
- **Language**: Kotlin
- **AI/ML**: MediaPipe LLM Inference (Gemma 2B int4)
- **Architecture**: MVVM + Clean Architecture
- **Threading**: Coroutines with Dispatchers.Default for inference
- **UI**: Material Design 3, Bottom Sheet Dialog
- **Build**: Gradle with Kotlin DSL

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog or later
- Android SDK 26+ (Target SDK 34)
- Internet connection for first-time model download

### Installation
1. Clone the repository
2. Open in Android Studio
3. Sync Gradle
4. Run on device or emulator (API 26+)

### First Run
The app will prompt you to download the Gemma 2B model (~1.5GB). This is a one-time download that enables fully offline inference.

## 📱 Usage

1. Open any app (Chrome, WhatsApp, etc.)
2. Select text
3. Tap "More" in the selection menu
4. Choose "SmartAction"
5. The app analyzes the text and suggests an action
6. Tap the action button to execute

## 🔒 Privacy Features

- **100% On-Device**: All AI inference happens locally, no data sent to servers
- **Sensitive Data Detection**: Automatically detects credit cards, SSN, and aborts processing
- **Privacy Toggle**: User control over privacy checks
- **No Tracking**: Zero analytics or telemetry

## 🎨 Google Standards Compliance

### Material Design 3
- Modern Material You components
- Adaptive color schemes
- Proper elevation and spacing

### Performance
- Coroutines for async operations
- Result caching for repeated queries
- Efficient memory management
- ProGuard optimization for release builds

### Code Quality
- Clean Architecture principles
- SOLID design patterns
- Kotlin best practices
- Comprehensive error handling

### Accessibility
- Content descriptions for images
- Proper touch targets (48dp minimum)
- Screen reader support

## 📊 Performance Metrics

- **Cold Start**: ~2-3s (model initialization)
- **Warm Inference**: 500-1000ms
- **Cached Results**: <50ms
- **APK Size**: ~15MB (model downloaded separately)

## 🛠️ Development

### Build Variants
- **Debug**: Includes logging and debugging tools
- **Release**: Optimized with ProGuard, ready for production

### Testing
```bash
./gradlew test           # Unit tests
./gradlew connectedTest  # Instrumented tests
```

### Code Style
Follows official Kotlin coding conventions and Android best practices.

## 📝 Model Information

- **Model**: Gemma 2B Instruct (int4 quantized)
- **Size**: ~1.5GB
- **Quantization**: INT4 for mobile optimization
- **Inference**: GPU-accelerated via MediaPipe

## 🤝 Contributing

This is a portfolio project for demonstrating Android and ML skills. Feedback and suggestions are welcome!

## 📄 License

MIT License - See LICENSE file for details

## 👤 Author

Built for Google role application - demonstrating:
- Android fundamentals (ProcessText, Activities, Services)
- Modern architecture (MVVM, Clean Architecture)
- ML integration (MediaPipe, on-device inference)
- Privacy-first design
- Material Design 3
- Kotlin coroutines
- Performance optimization

## 🔮 Future Enhancements

- Multi-language support
- Custom action definitions
- Clipboard integration
- Floating bubble UI
- More AI models (translation, summarization)
- Wear OS support
