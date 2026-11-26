import 'package:flutter_secure_storage/flutter_secure_storage.dart';

/// SECURITY: Secure Storage Service
/// Stores sensitive data (tokens, credentials) securely using platform-specific storage
/// - iOS: Keychain
/// - Android: Keystore
class SecureStorageService {
  static const String _tokenKey = 'auth_token';
  static const String _usernameKey = 'username';
  static const String _userRoleKey = 'user_role';

  final FlutterSecureStorage _storage = const FlutterSecureStorage(
    aOptions: AndroidOptions(
      // Use EncryptedSharedPreferences
      keyCipherAlgorithm: KeyCipherAlgorithm.RSA_ECB_OAEPwithSHA_256andMGF1Padding,
      storageCipherAlgorithm: StorageCipherAlgorithm.AES_GCM_NoPadding,
    ),
    iOptions: IOSOptions(
      accessibility: KeychainAccessibility.first_available_when_unlocked_this_device_only,
    ),
  );

  /// Saves authentication token securely
  Future<void> saveToken(String token) async {
    await _storage.write(key: _tokenKey, value: token);
  }

  /// Retrieves authentication token from secure storage
  Future<String?> getToken() async {
    return await _storage.read(key: _tokenKey);
  }

  /// Saves username securely
  Future<void> saveUsername(String username) async {
    await _storage.write(key: _usernameKey, value: username);
  }

  /// Retrieves username from secure storage
  Future<String?> getUsername() async {
    return await _storage.read(key: _usernameKey);
  }

  /// Saves user role securely
  Future<void> saveUserRole(String role) async {
    await _storage.write(key: _userRoleKey, value: role);
  }

  /// Retrieves user role from secure storage
  Future<String?> getUserRole() async {
    return await _storage.read(key: _userRoleKey);
  }

  /// Clears all sensitive data from secure storage
  Future<void> clearAll() async {
    await _storage.delete(key: _tokenKey);
    await _storage.delete(key: _usernameKey);
    await _storage.delete(key: _userRoleKey);
  }

  /// Checks if user is authenticated (token exists)
  Future<bool> isAuthenticated() async {
    final token = await getToken();
    return token != null && token.isNotEmpty;
  }
}
