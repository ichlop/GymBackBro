# GymBro Mobile App

A cross-platform Flutter mobile application for the GymBro Gym Management System. Works on both iOS and Android.

## Features

### Authentication
- User login/signup
- Role-based access (Admin/Athlete)
- Session management with local storage

### Admin Features
- **Athletes Management**: Add, view, and delete athletes
- **Rooms Management**: Create and manage gym rooms with capacity
- **Schedule Management**: Edit weekly schedule with time slots

### Athlete Features
- **Dashboard**: View profile and available rooms
- **Room Reservation**: Reserve rooms by selecting date and time
- **Browse Rooms**: View all available rooms and their capacity

## Project Structure

```
gymbro_app/
├── lib/
│   ├── config/
│   │   └── app_config.dart          # App configuration and colors
│   ├── providers/
│   │   └── auth_provider.dart       # Authentication state management
│   ├── services/
│   │   └── auth_service.dart        # API service calls
│   ├── screens/
│   │   ├── login_screen.dart        # Login UI
│   │   ├── signup_screen.dart       # Signup UI
│   │   ├── admin_dashboard_screen.dart
│   │   ├── admin_athletes_screen.dart
│   │   ├── admin_rooms_screen.dart
│   │   ├── admin_schedule_screen.dart
│   │   └── athlete_dashboard_screen.dart
│   └── main.dart                    # App entry point
├── pubspec.yaml                     # Dependencies
├── android/                         # Android native code
├── ios/                            # iOS native code
└── README.md                        # This file
```

## Technology Stack

- **Framework**: Flutter 3.0+
- **Language**: Dart 3.0+
- **State Management**: Provider
- **HTTP Client**: http
- **Local Storage**: shared_preferences
- **Backend**: Spring Boot (Spring Security sessions)

## Dependencies

```yaml
http: ^1.1.0              # HTTP requests
provider: ^6.0.0          # State management
shared_preferences: ^2.2.0 # Local storage
intl: ^0.19.0            # Internationalization
flutter_dotenv: ^5.1.0    # Environment variables
```

## Installation

### Prerequisites
- Flutter 3.0 or higher
- Dart 3.0 or higher
- iOS: Xcode 13+
- Android: Android Studio with SDK 21+

### Setup

1. **Clone the project**
   ```bash
   cd C:\Users\ichlopts\IdeaProjects\GymBro\gymbro_app
   ```

2. **Get dependencies**
   ```bash
   flutter pub get
   ```

3. **Update Backend URL**
   - Edit `lib/config/app_config.dart`
   - Change `baseUrl` to your Spring Boot server address

4. **Run the app**
   ```bash
   # Android
   flutter run -d <device-id>
   
   # iOS
   flutter run -d <device-id>
   ```

## API Integration

The app connects to the Spring Boot backend at `http://localhost:8080` (configurable).

### Authentication Endpoints
- `POST /login` - Login with username/password
- `POST /signup` - Create new account
- `GET /logout` - Logout

### Admin Endpoints
- `GET /users` - Get all users
- `POST /users/add` - Add new athlete
- `DELETE /users/delete/{username}` - Delete athlete
- `PATCH /users/updateRole/{username}` - Update user role
- `GET /admin/rooms/list` - List all rooms
- `POST /admin/rooms/add` - Add new room
- `DELETE /room/delete/{id}` - Delete room
- `GET /admin/schedule/schedule` - Get schedule
- `POST /admin/schedule/update` - Update schedule

### Athlete Endpoints
- `GET /athlete/dashboard` - Athlete dashboard data
- `POST /reservation/add` - Create reservation
- `GET /reservation/getByRoom` - Get room reservations
- `DELETE /reservation/delete` - Delete reservation

## Color Scheme

Matches the web application:
- **Primary**: #16A2AC (Teal)
- **Secondary**: #128A94 (Dark Teal)
- **Accent**: #FDC500 (Yellow/Gold)
- **Light**: #DFF6F8 (Light Teal)
- **Danger**: #E63946 (Red)

## Build Instructions

### Android APK
```bash
flutter build apk --release
# Output: build/app/outputs/apk/release/app-release.apk
```

### iOS IPA
```bash
flutter build ios --release
# Use Xcode to create IPA: build/ios/iphoneos/Runner.app
```

### Android App Bundle (for Play Store)
```bash
flutter build appbundle --release
# Output: build/app/outputs/bundle/release/app-release.aab
```

## Development Guidelines

### Code Style
- Follow Dart style guide (dartfmt)
- Use PascalCase for classes
- Use camelCase for variables and methods
- Use descriptive names

### State Management
- Use Provider for global state
- Use setState only for local widget state
- Keep business logic in providers

### API Calls
- All API calls through services layer
- Handle errors gracefully
- Show user-friendly error messages

### Testing
```bash
flutter test
```

## Common Issues

### Backend Connection Error
- Check if Spring Boot server is running
- Verify `baseUrl` in `app_config.dart`
- Check firewall settings

### Session Timeout
- Check Spring Security session configuration
- Verify CORS settings on backend
- Check cookie handling

### iOS Build Issues
```bash
cd ios
pod deintegrate
pod install
cd ..
flutter clean
flutter run
```

### Android Build Issues
```bash
flutter clean
flutter pub get
flutter run
```

## Performance Tips

1. **Image Optimization**
   - Use appropriate image sizes
   - Cache images locally when possible

2. **List Performance**
   - Use `ListView.builder()` for large lists
   - Implement pagination

3. **Network**
   - Implement request timeouts
   - Cache responses when appropriate
   - Use compression

## Security

- Passwords never stored in SharedPreferences (use system keychain)
- HTTPS should be used in production
- Validate all user inputs
- Never hardcode API credentials
- Implement certificate pinning for HTTPS

## Future Enhancements

- [ ] Biometric authentication
- [ ] Push notifications
- [ ] Offline mode
- [ ] Advanced schedule management
- [ ] User profile editing
- [ ] Attendance tracking
- [ ] Payment integration
- [ ] Reviews and ratings
- [ ] Live chat support

## Contributing

Follow these guidelines:
1. Create feature branch from `main`
2. Follow code style guidelines
3. Test thoroughly
4. Submit pull request

## License

Proprietary - GymBro

## Contact

For issues or questions, contact the development team.

## Changelog

### Version 1.0.0
- Initial release
- Basic authentication
- Admin dashboard
- Athlete dashboard
- Room management
- Schedule management
