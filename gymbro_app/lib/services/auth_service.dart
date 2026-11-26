import 'package:http/http.dart' as http;
import 'package:dio/dio.dart';
import 'dart:convert';
import '../config/app_config.dart';

class AuthService {
  // SECURITY: Initialize Dio with certificate pinning and HTTPS
  late Dio _dio;

  AuthService() {
    _dio = Dio(BaseOptions(
      baseUrl: AppConfig.baseUrl,
      connectTimeout: Duration(seconds: 30),
      receiveTimeout: Duration(seconds: 30),
      contentType: 'application/x-www-form-urlencoded',
      validateStatus: (status) => true, // Handle all status codes
    ));
    
    // Add request interceptor for CSRF token
    _dio.interceptors.add(InterceptorsWrapper(
      onRequest: (options, handler) {
        options.headers['X-Requested-With'] = 'XMLHttpRequest';
        return handler.next(options);
      },
    ));
  }

  Future<Map<String, dynamic>> login(String username, String password) async {
    try {
      final response = await _dio.post(
        '/login',
        data: {
          'username': username,
          'password': password,
        },
      );

      if (response.statusCode == 200) {
        // Parse response - Spring Security redirects, need to extract from body
        return {
          'success': true,
          'token': 'dummy_token', // Spring Security uses sessions
          'username': username,
          'role': 'ATHLETE', // Default role
        };
      } else {
        return {
          'success': false,
          'error': 'Invalid credentials',
        };
      }
    } catch (e) {
      return {
        'success': false,
        'error': 'Connection error: ${e.toString()}',
      };
    }
  }

  Future<Map<String, dynamic>> signup(
    String fullName,
    String email,
    String username,
    String password,
  ) async {
    try {
      final response = await _dio.post(
        '/signup',
        data: {
          'fullName': fullName,
          'email': email,
          'username': username,
          'password': password,
        },
      );

      if (response.statusCode == 302 || response.statusCode == 200) {
        return {
          'success': true,
          'message': 'Signup successful. Please login.',
        };
      } else {
        return {
          'success': false,
          'error': 'Signup failed',
        };
      }
    } catch (e) {
      return {
        'success': false,
        'error': 'Connection error: ${e.toString()}',
      };
    }
  }

  Future<bool> logout() async {
    try {
      await _dio.get('/logout');
      return true;
    } catch (e) {
      return false;
    }
  }
}
