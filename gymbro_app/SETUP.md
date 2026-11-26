# GymBro Mobile App - Setup Guide

## Quick Start

### 1. Flutter Installation

#### Windows
```bash
# Download Flutter SDK from https://flutter.dev/docs/get-started/install/windows
# Extract to C:\src\flutter

# Add to PATH:
C:\src\flutter\bin

# Verify installation
flutter doctor
```

#### macOS
```bash
brew install flutter

# Add to PATH in ~/.zshrc or ~/.bash_profile:
export PATH="$PATH:/usr/local/opt/flutter/bin"

# Verify installation
flutter doctor
```

#### Linux
```bash
# Download from https://flutter.dev/docs/get-started/install/linux
# Extract and add to PATH

# Verify installation
flutter doctor
```

### 2. Android Development Setup

```bash
# Install Android SDK (via Android Studio)
flutter config --android-sdk /path/to/android/sdk

# Accept Android licenses
flutter doctor --android-licenses

# Create emulator or connect physical device
adb devices
```

### 3. iOS Development Setup (macOS only)

```bash
# Install Xcode
xcode-select --install

# Install CocoaPods
sudo gem install cocoapods

# Install iOS dependencies
cd ios
pod install
cd ..
```

### 4. Project Setup

```bash
cd C:\Users\ichlopts\IdeaProjects\GymBro\gymbro_app

# Get dependencies
flutter pub get

# Run code generator (if needed)
flutter pub run build_runner build
```

### 5. Running the App

```bash
# List available devices
flutter devices

# Run on specific device
flutter run -d <device-id>

# Run in debug mode
flutter run

# Run in release mode
flutter run --release

# Run with verbose logging
flutter run -v
```

## Configuration

### Backend Configuration

Edit `lib/config/app_config.dart`:

```dart
static const String baseUrl = 'http://your-server:8080';
```

### Environment Variables

Create `.env` file:

```
API_BASE_URL=http://localhost:8080
APP_NAME=GymBro
APP_VERSION=1.0.0
```

## IDE Setup

### Android Studio
1. Open Android Studio
2. Plugins → Flutter → Install
3. Plugins → Dart → Install
4. Open the gymbro_app folder

### VS Code
```bash
# Install extensions
code --install-extension Dart-Code.dart-code
code --install-extension Dart-Code.flutter

# Open project
code C:\Users\ichlopts\IdeaProjects\GymBro\gymbro_app
```

## Development Workflow

### Running Tests
```bash
flutter test
```

### Code Analysis
```bash
flutter analyze
```

### Format Code
```bash
dart format lib/
```

### Build APK (Android)
```bash
flutter build apk --release
# Output: build/app/outputs/apk/release/app-release.apk
```

### Build IPA (iOS)
```bash
flutter build ios --release
# Output: build/ios/iphoneos/Runner.app
```

## Common Commands

```bash
# Clean build
flutter clean

# Get dependencies
flutter pub get

# Upgrade dependencies
flutter pub upgrade

# Create new screen/widget
flutter create --template=widget new_screen

# Run with specific flavor
flutter run --flavor staging

# Hot reload during development
flutter run
# Then press 'r' for hot reload

# Hot restart
# Press 'R' (capital R) for hot restart

# Stop app
# Press 'q' to quit
```

## Troubleshooting

### Flutter Doctor Issues

```bash
# Full doctor report
flutter doctor -v

# Check specific tools
flutter doctor --android-licenses
flutter doctor --ios-licenses
```

### Build Issues

#### Android
```bash
# Clean and rebuild
flutter clean
cd android
./gradlew clean
cd ..
flutter pub get
flutter run
```

#### iOS
```bash
# Clean and rebuild
flutter clean
rm -rf ios/Pods ios/Podfile.lock
cd ios
pod install
cd ..
flutter pub get
flutter run
```

### Emulator Issues

```bash
# List emulators
flutter emulators

# Launch emulator
flutter emulators --launch <emulator-name>

# Kill all emulators
killall emulator
```

### Device Connection

```bash
# List connected devices
adb devices

# Disconnect device
adb disconnect

# Connect via WiFi
adb connect <device-ip>:5555

# Reconnect via USB
adb usb
```

## Debugging

### Debug Print
```dart
print('Debug message');
debugPrint('Long debug message');
```

### Dart DevTools
```bash
flutter pub global activate devtools
devtools
```

### Inspector
```bash
# Enable layout debugging
flutter run --trace-widget-builds
```

## Performance Profiling

```bash
# Profile mode
flutter run --profile

# Release mode
flutter run --release

# Trace performance
flutter run --trace-startup
```

## Testing

### Unit Tests
```dart
// test/widget_test.dart
void main() {
  test('Login validation', () {
    expect(validateEmail('test@example.com'), true);
  });
}
```

### Widget Tests
```dart
testWidgets('Login button click', (WidgetTester tester) async {
  await tester.pumpWidget(const MyApp());
  await tester.tap(find.byType(ElevatedButton));
  await tester.pump();
  expect(find.byType(LoginScreen), findsOneWidget);
});
```

### Run Tests
```bash
flutter test
flutter test --coverage
flutter test -v
```

## Deployment

### Play Store (Android)
1. Create Google Play Developer account
2. Create app in Play Console
3. Generate signing key
4. Build release APK/AAB
5. Upload to Play Console

### App Store (iOS)
1. Create Apple Developer account
2. Create app in App Store Connect
3. Set up signing certificates
4. Build release IPA
5. Upload to TestFlight/App Store

## Version Management

Update version in `pubspec.yaml`:
```yaml
version: 1.0.0+1
# Format: major.minor.patch+build
```

## Git Workflow

```bash
# Clone
git clone <repo>
cd gymbro_app

# Create feature branch
git checkout -b feature/feature-name

# Make changes
git add .
git commit -m "Implement feature"

# Push
git push origin feature/feature-name

# Create pull request
```

## Useful Resources

- [Flutter Documentation](https://flutter.dev/docs)
- [Dart Language Guide](https://dart.dev/guides)
- [Flutter Packages](https://pub.dev)
- [Material Design](https://material.io/design)
- [Provider Package](https://pub.dev/packages/provider)

## Support

For issues:
1. Check Flutter documentation
2. Search Stack Overflow
3. Open GitHub issue
4. Contact development team

## Next Steps

1. ✅ Install Flutter
2. ✅ Install Android SDK/Xcode
3. ✅ Clone project
4. ✅ Run `flutter pub get`
5. ✅ Configure backend URL
6. ✅ Run `flutter run`
7. 🚀 Start developing!
