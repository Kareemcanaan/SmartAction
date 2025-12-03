# Project Structure

```
SmartAction/
├── app/
│   ├── build.gradle.kts                    # App-level build configuration
│   ├── proguard-rules.pro                  # ProGuard optimization rules
│   │
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml         # App manifest with ProcessText intent
│       │   │
│       │   ├── java/com/smartaction/app/
│       │   │   │
│       │   │   ├── SmartActionApplication.kt    # Application class
│       │   │   │
│       │   │   ├── presentation/           # UI Layer
│       │   │   │   ├── main/
│       │   │   │   │   ├── MainActivity.kt
│       │   │   │   │   └── MainViewModel.kt
│       │   │   │   │
│       │   │   │   └── processtext/
│       │   │   │       ├── ProcessTextActivity.kt
│       │   │   │       ├── ProcessTextBottomSheet.kt
│       │   │   │       └── ProcessTextViewModel.kt
│       │   │   │
│       │   │   ├── domain/                 # Business Logic Layer
│       │   │   │   ├── model/
│       │   │   │   │   ├── ClassificationResult.kt
│       │   │   │   │   └── IntentCategory.kt
│       │   │   │   │
│       │   │   │   ├── repository/
│       │   │   │   │   ├── InferenceRepository.kt
│       │   │   │   │   └── ModelRepository.kt
│       │   │   │   │
│       │   │   │   └── usecase/
│       │   │   │       ├── CheckSensitiveDataUseCase.kt
│       │   │   │       └── ClassifyTextUseCase.kt
│       │   │   │
│       │   │   ├── data/                   # Data Layer
│       │   │   │   ├── cache/
│       │   │   │   │   └── ResultCache.kt
│       │   │   │   │
│       │   │   │   └── repository/
│       │   │   │       ├── InferenceRepositoryImpl.kt
│       │   │   │       └── ModelRepositoryImpl.kt
│       │   │   │
│       │   │   └── di/                     # Dependency Injection
│       │   │       └── ViewModelFactory.kt
│       │   │
│       │   └── res/                        # Resources
│       │       ├── layout/
│       │       │   ├── activity_main.xml
│       │       │   └── bottom_sheet_process_text.xml
│       │       │
│       │       ├── values/
│       │       │   ├── colors.xml
│       │       │   ├── strings.xml
│       │       │   └── themes.xml
│       │       │
│       │       └── mipmap-*/               # App icons
│       │
│       └── test/                           # Unit Tests
│           └── java/com/smartaction/app/
│               ├── domain/
│               │   ├── model/
│               │   │   └── IntentCategoryTest.kt
│               │   └── usecase/
│               │       └── CheckSensitiveDataUseCaseTest.kt
│               │
│               └── data/
│                   └── cache/
│                       └── ResultCacheTest.kt
│
├── build.gradle.kts                        # Project-level build config
├── settings.gradle.kts                     # Gradle settings
├── gradle.properties                       # Gradle properties
├── .gitignore                             # Git ignore rules
│
├── README.md                              # Project overview
├── ARCHITECTURE.md                        # Architecture documentation
├── SETUP.md                               # Setup guide
├── GOOGLE_STANDARDS.md                    # Standards compliance
├── INTERVIEW_TALKING_POINTS.md            # Interview prep
├── PROJECT_STRUCTURE.md                   # This file
└── LICENSE                                # MIT License
```

## Layer Responsibilities

### Presentation Layer (`presentation/`)
- **Purpose**: Handle UI and user interactions
- **Components**: Activities, ViewModels, Bottom Sheets
- **Dependencies**: Domain layer only
- **Key Files**:
  - `ProcessTextActivity.kt`: Entry point for ProcessText intent
  - `ProcessTextViewModel.kt`: State management for text processing
  - `ProcessTextBottomSheet.kt`: Floating UI component

### Domain Layer (`domain/`)
- **Purpose**: Business logic and rules
- **Components**: Models, Use Cases, Repository Interfaces
- **Dependencies**: None (pure Kotlin)
- **Key Files**:
  - `ClassifyTextUseCase.kt`: Orchestrates text classification
  - `CheckSensitiveDataUseCase.kt`: Privacy validation
  - `IntentCategory.kt`: Supported intent types

### Data Layer (`data/`)
- **Purpose**: Data access and external integrations
- **Components**: Repository Implementations, Cache
- **Dependencies**: Domain layer interfaces
- **Key Files**:
  - `InferenceRepositoryImpl.kt`: MediaPipe integration
  - `ModelRepositoryImpl.kt`: Model download and storage
  - `ResultCache.kt`: In-memory caching

### DI Layer (`di/`)
- **Purpose**: Object creation and dependency management
- **Components**: ViewModelFactory
- **Pattern**: Manual DI (lightweight)

## Key Design Patterns

### 1. Repository Pattern
```
ViewModel → Use Case → Repository Interface → Repository Implementation
```

### 2. MVVM Pattern
```
View (Activity/Fragment) ← StateFlow ← ViewModel
```

### 3. Use Case Pattern
```
Single responsibility business operations
Each use case does one thing well
```

### 4. State Management
```
Sealed classes for exhaustive state handling
StateFlow for reactive updates
```

## Data Flow Example

### Text Classification Flow:
```
1. User selects text in any app
2. ProcessTextActivity receives intent
3. Shows ProcessTextBottomSheet
4. ProcessTextViewModel.processText()
5. CheckSensitiveDataUseCase validates
6. Check ResultCache for existing result
7. If not cached: ClassifyTextUseCase
8. InferenceRepository.classifyText()
9. MediaPipe generates response
10. Result cached and emitted via StateFlow
11. UI updates with classification
12. User taps action button
13. Deep link launched
14. Activity finishes
```

## File Naming Conventions

### Kotlin Files:
- Activities: `*Activity.kt`
- ViewModels: `*ViewModel.kt`
- Fragments/Sheets: `*Fragment.kt`, `*BottomSheet.kt`
- Use Cases: `*UseCase.kt`
- Repositories: `*Repository.kt`, `*RepositoryImpl.kt`
- Models: Plain names (e.g., `User.kt`)

### Layout Files:
- Activities: `activity_*.xml`
- Fragments: `fragment_*.xml`
- Bottom Sheets: `bottom_sheet_*.xml`
- List Items: `item_*.xml`

### Resource Files:
- Colors: `colors.xml`
- Strings: `strings.xml`
- Themes: `themes.xml`
- Dimensions: `dimens.xml`

## Module Dependencies

```
Presentation Layer
    ↓ depends on
Domain Layer
    ↑ implemented by
Data Layer
```

**Dependency Rule**: Dependencies point inward. Domain layer has no dependencies.

## Testing Structure

### Unit Tests (`test/`)
- Domain layer logic
- Use cases
- Cache functionality
- Model parsing

### Integration Tests (`androidTest/`)
- Repository implementations
- Database operations
- End-to-end flows

## Build Configuration

### Gradle Files:
- `build.gradle.kts` (project): Plugin versions
- `app/build.gradle.kts`: Dependencies, build config
- `settings.gradle.kts`: Module configuration
- `gradle.properties`: JVM args, Android config

### Build Variants:
- **Debug**: Development build with logging
- **Release**: Optimized with ProGuard

## Resource Organization

### Layouts:
- One layout per screen/component
- Use ConstraintLayout for complex layouts
- Use LinearLayout for simple stacks
- Material components throughout

### Values:
- `colors.xml`: Color palette
- `strings.xml`: All user-facing text
- `themes.xml`: App themes and styles
- `dimens.xml`: Spacing and sizes (if needed)

## Documentation Files

### For Developers:
- `README.md`: Quick overview
- `ARCHITECTURE.md`: Deep dive into architecture
- `SETUP.md`: Getting started guide
- `PROJECT_STRUCTURE.md`: This file

### For Interviews:
- `INTERVIEW_TALKING_POINTS.md`: Key discussion points
- `GOOGLE_STANDARDS.md`: Standards compliance

### Legal:
- `LICENSE`: MIT License

## Adding New Features

### To add a new intent category:
1. Add to `IntentCategory.kt` enum
2. Update system prompt in `InferenceRepositoryImpl.kt`
3. Add action handler in `ProcessTextActivity.kt`
4. Update tests

### To add a new screen:
1. Create Activity in `presentation/`
2. Create ViewModel
3. Create layout XML
4. Add to AndroidManifest.xml
5. Wire up in DI

### To add a new data source:
1. Create repository interface in `domain/repository/`
2. Create implementation in `data/repository/`
3. Add to ViewModelFactory
4. Create use case if needed

## Code Organization Principles

1. **Package by Feature**: Group related files together
2. **Layer Separation**: Clear boundaries between layers
3. **Single Responsibility**: Each class does one thing
4. **Dependency Inversion**: Depend on abstractions
5. **Open/Closed**: Open for extension, closed for modification

## Quick Navigation

### Want to understand...
- **How ProcessText works?** → `ProcessTextActivity.kt`
- **How AI inference works?** → `InferenceRepositoryImpl.kt`
- **How privacy checks work?** → `CheckSensitiveDataUseCase.kt`
- **How caching works?** → `ResultCache.kt`
- **How state management works?** → `ProcessTextViewModel.kt`
- **How model download works?** → `ModelRepositoryImpl.kt`

### Want to modify...
- **UI appearance?** → `res/layout/` and `res/values/themes.xml`
- **Intent categories?** → `IntentCategory.kt`
- **System prompt?** → `InferenceRepositoryImpl.kt`
- **Privacy rules?** → `CheckSensitiveDataUseCase.kt`
- **Cache behavior?** → `ResultCache.kt`
