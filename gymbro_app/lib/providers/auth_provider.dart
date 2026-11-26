import 'package:flutter/material.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import '../services/auth_service.dart';
import '../services/secure_storage_service.dart';

class AuthProvider extends ChangeNotifier {
  final AuthService _authService = AuthService();
  final SecureStorageService _secureStorage = SecureStorageService();
  
  String? _token;
  String? _username;
  String? _userRole;
  bool _isLoading = false;
  String? _error;

  // Getters
  String? get token => _token;
  String? get username => _username;
  String? get userRole => _userRole;
  bool get isLoading => _isLoading;
  String? get error => _error;
  bool get isAuthenticated => _token != null;

  // Login
  Future<bool> login(String username, String password) async {
    _isLoading = true;
    _error = null;
    notifyListeners();

    try {
      final response = await _authService.login(username, password);
      
      if (response['success']) {
        _token = response['token'];
        _username = response['username'];
        _userRole = response['role'];
        
        // SECURITY: Save to secure storage instead of SharedPreferences
        await _secureStorage.saveToken(_token!);
        await _secureStorage.saveUsername(_username!);
        await _secureStorage.saveUserRole(_userRole!);
        
        _isLoading = false;
        notifyListeners();
        return true;
      } else {
        _error = response['error'] ?? 'Login failed';
        _isLoading = false;
        notifyListeners();
        return false;
      }
    } catch (e) {
      _error = e.toString();
      _isLoading = false;
      notifyListeners();
      return false;
    }
  }

  // Signup
  Future<bool> signup(String fullName, String email, String username, String password) async {
    _isLoading = true;
    _error = null;
    notifyListeners();

    try {
      final response = await _authService.signup(fullName, email, username, password);
      
      if (response['success']) {
        _isLoading = false;
        notifyListeners();
        return true;
      } else {
        _error = response['error'] ?? 'Signup failed';
        _isLoading = false;
        notifyListeners();
        return false;
      }
    } catch (e) {
      _error = e.toString();
      _isLoading = false;
      notifyListeners();
      return false;
    }
  }

  // Logout
  Future<void> logout() async {
    _token = null;
    _username = null;
    _userRole = null;
    
    // SECURITY: Clear from secure storage
    await _secureStorage.clearAll();
    
    notifyListeners();
  }

  // Check existing session
  Future<void> checkExistingSession() async {
    // SECURITY: Load from secure storage
    _token = await _secureStorage.getToken();
    _username = await _secureStorage.getUsername();
    _userRole = await _secureStorage.getUserRole();
    notifyListeners();
  }
}
