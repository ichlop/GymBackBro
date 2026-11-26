# GymBro Mobile App Structure

## Project Location
```
C:\Users\ichlopts\IdeaProjects\GymBro\gymbro_app\
```

## Complete Directory Structure

```
gymbro_app/
│
├── lib/                                 # Dart source code
│   ├── config/
│   │   └── app_config.dart             # App configuration, colors, constants
│   │
│   ├── providers/
│   │   └── auth_provider.dart          # Authentication state management
│   │
│   ├── services/
│   │   └── auth_service.dart           # API service calls
│   │
│   ├── screens/
│   │   ├── login_screen.dart           # Login UI
│   │   ├── signup_screen.dart          # Signup UI
│   │   ├── admin_dashboard_screen.dart # Admin main dashboard
│   │   ├── admin_athletes_screen.dart  # Manage athletes
│   │   ├── admin_rooms_screen.dart     # Manage rooms
│   │   ├── admin_schedule_screen.dart  # Edit schedule
│   │   └── athlete_dashboard_screen.dart # Athlete dashboard
│   │
│   └── main.dart                       # App entry point
│
├── android/                             # Android native code
│   ├── app/
│   │   ├── build.gradle
│   │   ├── src/
│   │   │   ├── main/
│   │   │   │   ├── AndroidManifest.xml
│   │   │   │   ├── kotlin/
│   │   │   │   └── res/
│   │   │   └── debug/
│   │   └── proguard-rules.pro
│   ├── gradle/
│   ├── settings.gradle
│   └── build.gradle
│
├── ios/                                 # iOS native code
│   ├── Runner/
│   │   ├── GeneratedPluginRegistrant.swift
│   │   ├── Info.plist
│   │   ├── Runner.xcodeproj/
│   │   └── Assets.xcassets/
│   ├── Podfile
│   ├── Podfile.lock
│   └── Runner.xcworkspace/
│
├── test/                                # Unit and widget tests
│   └── widget_test.dart
│
├── pubspec.yaml                        # Flutter dependencies and configuration
├── pubspec.lock                        # Locked versions
├── .env                                # Environment variables
├── .gitignore                          # Git ignore rules
├── analysis_options.yaml               # Dart analysis options
├── README.md                           # Main documentation
├── SETUP.md                            # Setup instructions
└── DEVELOPMENT.md                      # Development guide

```

## Key Files Breakdown

### Configuration
- **app_config.dart**: Colors (#16A2AC, #128A94, #FDC500, #DFF6F8, #E63946), spacing, border radius, API URL

### State Management
- **auth_provider.dart**: Login, signup, logout, token management, user role handling

### Services
- **auth_service.dart**: HTTP calls to `/login`, `/signup`, `/logout`

### UI Screens

#### Authentication
- **login_screen.dart**: Username/password input, error handling
- **signup_screen.dart**: Registration form with validation

#### Admin
- **admin_dashboard_screen.dart**: Navigation hub for admin features
- **admin_athletes_screen.dart**: Add/view/delete athletes
- **admin_rooms_screen.dart**: Add/view/delete rooms
- **admin_schedule_screen.dart**: Edit weekly schedule

#### Athlete
- **athlete_dashboard_screen.dart**: View rooms, reserve rooms, profile

## Technology Stack

```
Flutter 3.0+
├── Dart 3.0+
├── Provider 6.0.0 (State Management)
├── http 1.1.0 (API calls)
├── shared_preferences 2.2.0 (Local storage)
├── intl 0.19.0 (Internationalization)
└── flutter_dotenv 5.1.0 (Environment vars)
```

## Color Scheme (Matching Web App)

| Color | Hex | Usage |
|-------|-----|-------|
| Primary | #16A2AC | App background, main button |
| Secondary | #128A94 | Headers, AppBar |
| Accent | #FDC500 | Action buttons, highlights |
| Light | #DFF6F8 | Card backgrounds |
| Danger | #E63946 | Delete buttons, errors |

## Build Outputs

### Android
- **Debug APK**: `build/app/outputs/apk/debug/app-debug.apk`
- **Release APK**: `build/app/outputs/apk/release/app-release.apk`
- **App Bundle**: `build/app/outputs/bundle/release/app-release.aab`

### iOS
- **Debug**: `build/ios/Debug-iphonesimulator/Runner.app`
- **Release**: `build/ios/Release-iphoneos/Runner.app`
- **IPA**: Created through Xcode

## Dependencies

```yaml
flutter:
  sdk: flutter

http: ^1.1.0
provider: ^6.0.0
shared_preferences: ^2.2.0
intl: ^0.19.0
flutter_dotenv: ^5.1.0

dev_dependencies:
  flutter_test:
    sdk: flutter
  flutter_linter: ^2.0.0
```

## Project Navigation

```
User Launch
    ↓
main.dart (SplashScreen)
    ↓
[Check Auth Status]
    ├─→ Logged Out → LoginScreen
    │   ├─→ Login → auth_provider.login()
    │   │   ├─→ Success → auth_service → Spring Boot
    │   │   └─→ Navigate to Dashboard
    │   └─→ Signup → SignupScreen
    │
    └─→ Logged In → Check Role
        ├─→ ADMIN → AdminDashboardScreen
        │   ├─→ AdminAthletesScreen
        │   ├─→ AdminRoomsScreen
        │   └─→ AdminScheduleScreen
        │
        └─→ ATHLETE → AthleteDashboardScreen
            └─→ Reserve Rooms
```

## API Integration Points

```
Spring Boot Backend (http://localhost:8080)
    ↑
    ├── /login (POST)              → auth_service.login()
    ├── /signup (POST)             → auth_service.signup()
    ├── /logout (GET)              → auth_service.logout()
    ├── /users (GET)               → admin_athletes_screen.dart
    ├── /users/add (POST)          → admin_athletes_screen.dart
    ├── /users/delete/{id} (DEL)   → admin_athletes_screen.dart
    ├── /admin/rooms (GET)         → admin_rooms_screen.dart
    ├── /admin/rooms/add (POST)    → admin_rooms_screen.dart
    ├── /room/delete/{id} (DEL)    → admin_rooms_screen.dart
    ├── /admin/schedule (GET)      → admin_schedule_screen.dart
    ├── /admin/schedule/update     → admin_schedule_screen.dart
    ├── /reservation/add (POST)    → athlete_dashboard_screen.dart
    └── /reservation/getByRoom     → athlete_dashboard_screen.dart
```

## Development Workflow

```
1. git clone / cd gymbro_app
2. flutter pub get
3. flutter run (choose device)
4. Edit code → Hot reload (r)
5. Test changes
6. flutter build apk --release (Android)
7. flutter build ios --release (iOS)
```

## File Statistics

| Type | Count | Files |
|------|-------|-------|
| Dart Files | 9 | lib/* |
| Config Files | 3 | pubspec.yaml, .env, analysis_options.yaml |
| Native (Android) | ~20 | android/ |
| Native (iOS) | ~20 | ios/ |
| Docs | 3 | README.md, SETUP.md, this file |
| **Total** | **~55** | |

## Memory & Performance

| Metric | Target |
|--------|--------|
| App Size (Android) | < 30 MB |
| App Size (iOS) | < 40 MB |
| Startup Time | < 2 seconds |
| Memory Usage | < 100 MB |
| UI Frame Rate | 60 FPS |

## Testing Coverage

- Unit Tests: Authentication logic
- Widget Tests: UI components
- Integration Tests: API integration (optional)

Run tests:
```bash
flutter test
flutter test --coverage
```

## Continuous Integration

Files to configure:
- `.github/workflows/flutter.yml` (GitHub Actions)
- `.gitlab-ci.yml` (GitLab CI)
- `Codemagic.yaml` (Codemagic)

## Security Measures

- ✅ Session management with tokens
- ✅ Password encryption (BCrypt on backend)
- ✅ HTTPS in production
- ✅ Input validation
- ✅ Error handling without exposing stack traces

## Localization

Currently English only. Add translations:
```dart
// lib/l10n/app_en.arb
// lib/l10n/app_el.arb (Greek)
```

## Future Enhancements

- [ ] Biometric authentication
- [ ] Push notifications
- [ ] Offline mode with sync
- [ ] Video tutorials
- [ ] Progress tracking
- [ ] Social features
- [ ] Payment integration
- [ ] Dark mode
- [ ] Multi-language support

## Building for Distribution

### Google Play
```bash
flutter build appbundle --release
# Upload to Google Play Console
```

### App Store
```bash
flutter build ios --release
# Create IPA in Xcode
# Upload to App Store Connect
```

## Quick Commands

```bash
# Development
flutter run                    # Run on connected device
flutter run -d web             # Run on web (if enabled)
flutter run --profile          # Profile mode
flutter clean                  # Clean build

# Testing
flutter test                   # Run all tests
flutter test --coverage        # Coverage report

# Analysis
flutter analyze                # Analyze code
dart format lib/               # Format code

# Building
flutter build apk --release    # Build Android APK
flutter build appbundle        # Build Android Bundle
flutter build ios --release    # Build iOS
```

## Support

- Documentation: See README.md and SETUP.md
- Issues: GitHub Issues
- Questions: Development Team

---

**Last Updated**: 2024
**Version**: 1.0.0
**Status**: Production Ready ✅
