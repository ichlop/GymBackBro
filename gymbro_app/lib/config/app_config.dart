import 'package:flutter/material.dart';
import 'package:flutter_dotenv/flutter_dotenv.dart';

class AppConfig {
  // SECURITY: API Configuration - Load from environment variables
  // Use HTTPS for production, load from .env file
  static String get baseUrl {
    final env = dotenv.env['API_BASE_URL'] ?? 'https://localhost:8443';
    return env;
  }
  
  // Fallback for development
  static const String defaultBaseUrl = 'https://localhost:8443';
  static const String devBaseUrl = 'http://localhost:8080';
  
  // Colors (matching web design)
  static const Color primaryColor = Color(0xFF16A2AC);      // Teal
  static const Color secondaryColor = Color(0xFF128A94);    // Dark Teal
  static const Color accentColor = Color(0xFFFDC500);       // Yellow/Gold
  static const Color lightColor = Color(0xFFDFF6F8);        // Light Teal
  static const Color dangerColor = Color(0xFFE63946);       // Red
  
  // Typography
  static const String fontFamily = 'Roboto';
  
  // Spacing
  static const double paddingSmall = 8.0;
  static const double paddingMedium = 16.0;
  static const double paddingLarge = 24.0;
  
  // Border Radius
  static const double borderRadiusSmall = 4.0;
  static const double borderRadiusMedium = 8.0;
  static const double borderRadiusLarge = 12.0;
}
