# Architecture Documentation

## Overview
SmartAction follows Clean Architecture principles with MVVM pattern for the presentation layer.

## Layer Breakdown

### 1. Presentation Layer (`presentation/`)
**Responsibility**: UI and user interaction

#### Components:
- **Activities**: Entry points for the app
  - `MainActivity`: Model download and setup
  - `ProcessTextActivity`: Handles ProcessText intent
  
- **ViewModels**: Business logic for UI
  - `MainViewModel`: Manages model download state
  - `ProcessTextViewModel`: Handles text classification flow
  
- **UI Components**:
  - `ProcessTextBottomSheet`: Floating UI for text actions

**Key Patterns**:
- StateFlow for reactive UI updates
- ViewBinding for type-safe view access
- Lifecycle-aware components

### 2. Domain Layer (`domain/`)
**Responsibility**: Business logic and rules

#### Components:
- **Models**: Core data structures
  - `ClassificationResult`: Inference output
  - `IntentCategory`: Enum of supported categories
  
- **Use Cases**: Single-responsibility business operations
  - `ClassifyTextUseCase`: Orchestrates text classification
  - `CheckSensitiveDataUseCase`: Privacy validation
  
- **Repository Interfaces**: Contracts for data access
  - `InferenceRepository`: AI inference operations
  - `ModelRepository`: Model management

**Key Principles**:
- No Android dependencies
- Pure Kotlin/Java
- Testable without mocks

### 3. Data Layer (`data/`)
**Responsibility**: Data access and external integrations

#### Components:
- **Repository Implementations**:
  - `InferenceRepositoryImpl`: MediaPipe integration
  - `ModelRepositoryImpl`: Model download and storage
  
- **Cache**:
  - `ResultCache`: In-memory result caching

**Key Features**:
- Coroutines for async operations
- Result type for error handling
- Thread-safe caching

### 4. Dependency Injection (`di/`)
**Responsibility**: Object creation and lifecycle

#### Components:
- `ViewModelFactory`: Creates ViewModels with dependencies

**Pattern**: Manual DI (lightweight, no framework needed)

## Data Flow

### Text Classification Flow:
```
User selects text
    ↓
ProcessTextActivity receives intent
    ↓
ProcessTextViewModel.processText()
    ↓
CheckSensitiveDataUseCase (privacy check)
    ↓
Check ResultCache
    ↓
ClassifyTextUseCase
    ↓
InferenceRepository.classifyText()
    ↓
MediaPipe LLM Inference
    ↓
Result cached
    ↓
UI updated via StateFlow
    ↓
User taps action button
    ↓
Deep link launched
```

### Model Download Flow:
```
MainActivity launches
    ↓
MainViewModel.checkModelStatus()
    ↓
ModelRepository.isModelDownloaded()
    ↓
If not downloaded:
    User taps "Download"
    ↓
    ModelRepository.downloadModel()
    ↓
    Progress updates via callback
    ↓
    Model saved to app storage
    ↓
    UI shows "Ready"
```

## Threading Strategy

### Dispatchers:
- **Main**: UI updates, StateFlow emissions
- **Default**: AI inference (CPU-intensive)
- **IO**: File operations, network downloads

### Example:
```kotlin
viewModelScope.launch {
    // Main dispatcher
    _uiState.value = Loading
    
    withContext(Dispatchers.Default) {
        // Heavy computation
        val result = inference.generateResponse(prompt)
    }
    
    // Back to Main
    _uiState.value = Success(result)
}
```

## State Management

### UI State Pattern:
Each screen has a sealed class representing all possible states:

```kotlin
sealed class ProcessTextUiState {
    object Idle
    object Loading
    object SensitiveDataDetected
    data class Success(val result: ClassificationResult)
    data class Error(val message: String)
}
```

**Benefits**:
- Exhaustive when expressions
- Type-safe state handling
- Clear UI logic

## Error Handling

### Result Type:
All repository methods return `Result<T>`:

```kotlin
suspend fun classifyText(text: String): Result<ClassificationResult>
```

**Advantages**:
- Explicit error handling
- No exceptions in happy path
- Composable error recovery

### Error Propagation:
```
Repository (Result.failure)
    ↓
Use Case (propagates or transforms)
    ↓
ViewModel (converts to UI state)
    ↓
UI (displays error message)
```

## Caching Strategy

### ResultCache:
- **Type**: In-memory LRU cache
- **Size**: 50 entries max
- **TTL**: 5 minutes
- **Thread-safety**: ConcurrentHashMap

### Cache Key:
Raw text string (exact match required)

### Invalidation:
- Time-based (5 min expiry)
- Size-based (LRU eviction)
- Manual clear on low memory

## Privacy Architecture

### Sensitive Data Detection:
- **Layer**: Domain (Use Case)
- **Method**: Regex pattern matching
- **Patterns**: Credit cards, SSN
- **Action**: Abort processing, show warning

### Data Flow:
```
Text input
    ↓
CheckSensitiveDataUseCase
    ↓
If sensitive: Return early with warning
If safe: Continue to inference
```

### Privacy Guarantees:
1. All processing on-device
2. No network calls during inference
3. No data logging
4. User control via toggle

## Performance Optimizations

### 1. Model Loading:
- Lazy initialization
- Singleton instance
- Reused across inferences

### 2. Inference:
- Low temperature (0.1) for deterministic output
- Max tokens limited (10)
- Top-K = 1 for fastest decoding

### 3. Caching:
- Instant results for repeated queries
- Reduces battery usage
- Improves perceived performance

### 4. UI:
- ViewBinding (no findViewById)
- StateFlow (efficient updates)
- Bottom Sheet (lightweight overlay)

## Testing Strategy

### Unit Tests:
- Domain layer (Use Cases)
- ViewModels (with test coroutines)
- Cache logic

### Integration Tests:
- Repository implementations
- End-to-end flows

### UI Tests:
- ProcessText flow
- Bottom sheet interactions
- Error states

## Scalability Considerations

### Adding New Categories:
1. Add to `IntentCategory` enum
2. Update system prompt
3. Add action handler in `ProcessTextActivity`

### Adding New Features:
- Follow Clean Architecture layers
- Add use case for business logic
- Update ViewModel and UI

### Performance Scaling:
- Model quantization (already int4)
- Batch processing (if needed)
- Background pre-warming

## Security Considerations

### Model Integrity:
- Verify download checksum (TODO)
- Validate model format
- Secure storage in app-private directory

### Input Validation:
- Text length limits
- Sanitization before inference
- Sensitive data detection

### Deep Links:
- Validate URLs before launching
- Use Intent.FLAG_ACTIVITY_NEW_TASK
- Handle malformed intents gracefully

## Future Architecture Improvements

1. **Dependency Injection**: Migrate to Hilt/Koin
2. **Database**: Room for persistent cache
3. **Analytics**: Privacy-preserving metrics
4. **Testing**: Increase coverage to 80%+
5. **Modularization**: Split into feature modules
6. **Compose**: Migrate UI to Jetpack Compose
