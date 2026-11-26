# 🛡️ Security Fixes - Implementation Guide

This guide provides step-by-step fixes for all critical security issues.

---

## FIX #1: Secure Database Credentials

### Current (UNSAFE):
```properties
spring.datasource.username=root
spring.datasource.password=root
```

### Fixed (SAFE):

**Step 1**: Create environment variables file `env.properties`:
```properties
# DO NOT COMMIT THIS FILE TO GIT
DB_USERNAME=gymbro_user
DB_PASSWORD=SecurePassword123!@#$
DB_HOST=localhost
DB_PORT=3306
DB_NAME=mygym
JWT_SECRET=your_super_secret_jwt_key_minimum_32_chars_long_here
```

**Step 2**: Update `application.properties`:
```properties
# Database Configuration - Use environment variables
spring.datasource.url=jdbc:mysql://${DB_HOST:localhost}:${DB_PORT:3306}/${DB_NAME:mygym}?createDatabaseIfNotExist=true&useSSL=true&requireSSL=true
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:root}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# Hibernate Configuration
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect
spring.jpa.hibernate.ddl-auto=validate

# Security - Disable SQL debugging
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=false

# Logging
logging.level.org.springframework=WARN
logging.level.org.hibernate=WARN

# Connection Pool Security
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.connection-timeout=30000
```

**Step 3**: Set environment variables (Windows):
```bash
set DB_USERNAME=gymbro_user
set DB_PASSWORD=SecurePassword123!@#$
set DB_HOST=localhost
set DB_PORT=3306
set DB_NAME=mygym
java -jar gymbro.jar
```

Or (Linux/Mac):
```bash
export DB_USERNAME=gymbro_user
export DB_PASSWORD=SecurePassword123!@#$
export DB_HOST=localhost
export DB_PORT=3306
export DB_NAME=mygym
java -jar gymbro.jar
```

**Step 4**: Add to `.gitignore`:
```
env.properties
application-*.properties
*.env
.env
```

---

## FIX #2: Enable CSRF Protection

### Update `SecurityConfig.java`:

```java
package com.example.configuration;

import com.example.service.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private CustomLoginSuccessHandler customLoginSuccessHandler;

    @Bean
    public AuthenticationManager authManager(HttpSecurity http) throws Exception {
        AuthenticationManagerBuilder authManagerBuilder = http.getSharedObject(AuthenticationManagerBuilder.class);
        authManagerBuilder.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder());
        return authManagerBuilder.build();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Enable CSRF protection with cookie storage
                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        // Allow specific endpoints without CSRF for mobile apps
                        .ignoringRequestMatchers(
                            "/users/add",
                            "/users/delete/*",
                            "/users/updateRole/*",
                            "/admin/rooms/add",
                            "/room/delete/*",
                            "/reservation/add",
                            "/reservation/delete*"
                        )
                )
                // Authorization rules
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                            "/",
                            "/about",
                            "/rooms",
                            "/trainers",
                            "/contact",
                            "/css/**",
                            "/js/**",
                            "/images/**",
                            "/signup",
                            "/login"
                        ).permitAll()
                        .requestMatchers("/admin/**", "/users/**", "/room/**", "/reservation/**").hasAuthority("ADMIN")
                        .requestMatchers("/athlete/**").hasAuthority("ATHLETE")
                        .anyRequest().authenticated()
                )
                // Login configuration
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("username")
                        .passwordParameter("password")
                        .successHandler(customLoginSuccessHandler)
                        .permitAll()
                )
                // Logout configuration
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                // Security headers
                .headers(headers -> headers
                        .frameOptions().deny()
                        .and()
                        .contentTypeOptions()
                        .and()
                        .xssProtection()
                        .and()
                        .contentSecurityPolicy("default-src 'self'; script-src 'self' 'unsafe-inline'; style-src 'self' 'unsafe-inline'")
                )
                // Session security
                .sessionManagement(session -> session
                        .sessionFixationProtection(org.springframework.security.config.http.SessionFixationProtection.MIGRATE_SESSION)
                        .sessionConcurrency(concurrency -> concurrency
                                .maximumSessions(1)
                                .expiredUrl("/login")
                        )
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}
```

---

## FIX #3: Disable SQL Debugging

### Update `application.properties`:

```properties
# SECURITY: Disable SQL query logging in production
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=false

# Reduce logging noise
logging.level.org.springframework=WARN
logging.level.org.springframework.security=WARN
logging.level.org.hibernate=WARN
logging.level.org.springframework.web=WARN
```

---

## FIX #4: Add Input Validation

Create `src/main/java/com/example/service/ValidationService.java`:

```java
package com.example.service;

import org.springframework.stereotype.Service;
import java.util.regex.Pattern;

@Service
public class ValidationService {
    
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
    
    private static final Pattern USERNAME_PATTERN = 
        Pattern.compile("^[a-zA-Z0-9_-]{3,20}$");
    
    private static final Pattern PASSWORD_PATTERN = 
        Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$");

    public void validateEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }
        if (email.length() > 255) {
            throw new IllegalArgumentException("Email too long");
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException("Invalid email format");
        }
    }

    public void validateUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        if (username.length() < 3 || username.length() > 20) {
            throw new IllegalArgumentException("Username must be 3-20 characters");
        }
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            throw new IllegalArgumentException("Username can only contain letters, numbers, dash, underscore");
        }
    }

    public void validatePassword(String password) {
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }
        if (password.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters");
        }
        if (password.length() > 128) {
            throw new IllegalArgumentException("Password too long");
        }
        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            throw new IllegalArgumentException(
                "Password must contain: lowercase, uppercase, number, special char (@$!%*?&)"
            );
        }
    }

    public void validateFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name cannot be empty");
        }
        if (fullName.length() < 3 || fullName.length() > 100) {
            throw new IllegalArgumentException("Full name must be 3-100 characters");
        }
    }

    public void validateRoomName(String roomName) {
        if (roomName == null || roomName.isBlank()) {
            throw new IllegalArgumentException("Room name cannot be empty");
        }
        if (roomName.length() > 100) {
            throw new IllegalArgumentException("Room name too long");
        }
    }

    public void validateCapacity(int capacity) {
        if (capacity < 1 || capacity > 100) {
            throw new IllegalArgumentException("Capacity must be between 1 and 100");
        }
    }
}
```

Update `AuthController.java`:

```java
package com.example.controller;

import com.example.model.User;
import com.example.repository.UserRepository;
import com.example.service.ValidationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private ValidationService validationService;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/signup")
    public String signupForm(Model model) {
        model.addAttribute("user", new User());
        return "signup";
    }

    @PostMapping("/signup")
    public String signupSubmit(@ModelAttribute("user") User user, RedirectAttributes redirectAttributes) {
        try {
            // Validate inputs
            validationService.validateFullName(user.getFullName());
            validationService.validateEmail(user.getEmail());
            validationService.validateUsername(user.getUsername());
            validationService.validatePassword(user.getPassword());

            // Check duplicates
            if (userRepository.existsByUsername(user.getUsername())) {
                redirectAttributes.addFlashAttribute("error", "Username already taken");
                return "redirect:/signup";
            }
            if (userRepository.existsByEmail(user.getEmail())) {
                redirectAttributes.addFlashAttribute("error", "Email already in use");
                return "redirect:/signup";
            }

            // Create user
            user.setRole("ATHLETE");
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            userRepository.save(user);

            redirectAttributes.addFlashAttribute("success", "Registration successful. Please login.");
            return "redirect:/login";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/signup";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "An error occurred. Please try again.");
            return "redirect:/signup";
        }
    }
}
```

---

## FIX #5: Implement Rate Limiting

Add dependency to `pom.xml`:

```xml
<dependency>
    <groupId>io.github.bucket4j</groupId>
    <artifactId>bucket4j-core</artifactId>
    <version>7.6.0</version>
</dependency>

<dependency>
    <groupId>io.github.ratelimit</groupId>
    <artifactId>spring-cloud-starter-netflix-hystrix</artifactId>
    <version>2.2.10.RELEASE</version>
</dependency>
```

Create `src/main/java/com/example/filter/RateLimitFilter.java`:

```java
package com.example.filter;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Bucket4j;
import io.github.bucket4j.Refill;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitFilter implements Filter {

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String clientIp = getClientIp(httpRequest);
        String endpoint = httpRequest.getRequestURI();

        // Get or create bucket for this IP
        Bucket bucket = buckets.computeIfAbsent(clientIp + ":" + endpoint, k -> createBucket());

        if (bucket.tryConsume(1)) {
            chain.doFilter(request, response);
        } else {
            httpResponse.setStatus(HttpServletResponse.SC_TOO_MANY_REQUESTS);
            httpResponse.setContentType("application/json");
            httpResponse.getWriter().write("{\"error\":\"Rate limit exceeded\"}");
        }
    }

    private Bucket createBucket() {
        Bandwidth limit = Bandwidth.classic(100, Refill.intervally(100, Duration.ofMinutes(1)));
        return Bucket4j.builder()
                .addLimit(limit)
                .build();
    }

    private String getClientIp(HttpServletRequest request) {
        String clientIp = request.getHeader("X-Forwarded-For");
        if (clientIp == null || clientIp.isBlank()) {
            clientIp = request.getRemoteAddr();
        }
        return clientIp;
    }
}
```

---

## FIX #6: Add Security Headers

The SecurityConfig update above includes security headers. Key additions:

```java
.headers(headers -> headers
    .frameOptions().deny()  // Prevent clickjacking
    .and()
    .contentTypeOptions()   // Prevent MIME type sniffing
    .and()
    .xssProtection()        // Enable XSS protection
    .and()
    .contentSecurityPolicy("default-src 'self'; script-src 'self' 'unsafe-inline'; style-src 'self' 'unsafe-inline'")
)
```

---

## FIX #7: Implement Audit Logging

Create `src/main/java/com/example/service/AuditService.java`:

```java
package com.example.service;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.logging.Logger;

@Service
public class AuditService {
    
    private static final Logger logger = Logger.getLogger(AuditService.class.getName());

    public void logAuthEvent(String username, String eventType, boolean success, HttpServletRequest request) {
        String clientIp = getClientIp(request);
        String message = String.format(
            "[AUDIT] %s | Event: %s | Username: %s | Status: %s | IP: %s | Time: %s",
            eventType,
            eventType,
            username,
            success ? "SUCCESS" : "FAILURE",
            clientIp,
            LocalDateTime.now()
        );
        logger.info(message);
    }

    public void logUserModification(String admin, String user, String action, HttpServletRequest request) {
        String clientIp = getClientIp(request);
        String message = String.format(
            "[AUDIT] USER_MODIFICATION | Admin: %s | User: %s | Action: %s | IP: %s | Time: %s",
            admin,
            user,
            action,
            clientIp,
            LocalDateTime.now()
        );
        logger.info(message);
    }

    public void logRoomModification(String admin, String room, String action, HttpServletRequest request) {
        String clientIp = getClientIp(request);
        String message = String.format(
            "[AUDIT] ROOM_MODIFICATION | Admin: %s | Room: %s | Action: %s | IP: %s | Time: %s",
            admin,
            room,
            action,
            clientIp,
            LocalDateTime.now()
        );
        logger.info(message);
    }

    private String getClientIp(HttpServletRequest request) {
        String clientIp = request.getHeader("X-Forwarded-For");
        if (clientIp == null || clientIp.isBlank()) {
            clientIp = request.getRemoteAddr();
        }
        return clientIp;
    }
}
```

---

## FIX #8: Setup HTTPS/TLS

### Generate Self-Signed Certificate (Development):

```bash
keytool -genkey -alias tomcat -storetype PKCS12 -keyalg RSA -keysize 2048 -keystore keystore.p12 -validity 365

# When prompted:
# Password: changeit
# First/Last Name: localhost
# Organization: GymBro
# City: Your City
# State: Your State
# Country: GR (or your country)
```

Add to `application.properties`:

```properties
# HTTPS Configuration
server.ssl.key-store=classpath:keystore.p12
server.ssl.key-store-password=changeit
server.ssl.key-store-type=PKCS12
server.ssl.key-alias=tomcat
server.port=8443

# Enforce HTTPS
server.servlet.session.cookie.secure=true
server.servlet.session.cookie.http-only=true
server.servlet.session.cookie.same-site=strict
```

---

## FIX #9: Flutter Mobile App Security

### Update `lib/config/app_config.dart`:

```dart
class AppConfig {
  // Use HTTPS in production
  static const String baseUrl = 'https://api.yourdomain.com';
  
  // Or load from environment
  static String get baseUrl {
    const String env = String.fromEnvironment('API_BASE_URL', defaultValue: 'https://localhost:8443');
    return env;
  }
  
  // Enable SSL certificate pinning
  static const bool enableCertificatePinning = true;
  static const String certificatePem = '''-----BEGIN CERTIFICATE-----
  ... your certificate here ...
  -----END CERTIFICATE-----''';
}
```

### Add Secure Token Storage:

Add to `pubspec.yaml`:

```yaml
dependencies:
  flutter_secure_storage: ^9.0.0
```

Update `lib/providers/auth_provider.dart`:

```dart
import 'package:flutter_secure_storage/flutter_secure_storage.dart';

class AuthProvider extends ChangeNotifier {
  final _secureStorage = const FlutterSecureStorage();
  
  Future<void> _saveToken(String token) async {
    await _secureStorage.write(
      key: 'auth_token',
      value: token,
      aOptions: _getAndroidOptions(),
      iOptions: _getIOSOptions(),
    );
  }

  Future<String?> _getToken() async {
    return await _secureStorage.read(
      key: 'auth_token',
      aOptions: _getAndroidOptions(),
      iOptions: _getIOSOptions(),
    );
  }

  Future<void> _deleteToken() async {
    await _secureStorage.delete(
      key: 'auth_token',
      aOptions: _getAndroidOptions(),
      iOptions: _getIOSOptions(),
    );
  }

  AndroidOptions _getAndroidOptions() => const AndroidOptions(
    keyCipherAlgorithm: KeyCipherAlgorithm.RSA_ECB_OAEPwithSHA_256andMGF1Padding,
  );

  IOSOptions _getIOSOptions() => const IOSOptions(
    accessibility: KeychainAccessibility.first_this_device_this_app_only,
  );
}
```

---

## Testing & Verification

After implementing fixes, run:

```bash
# Build
mvn clean package

# Check for vulnerabilities
mvn org.owasp:dependency-check-maven:check

# Security analysis
mvn spotbugs:check

# Test HTTPS
curl -k https://localhost:8443/

# Test CSRF
curl -X POST http://localhost:8443/logout

# Test rate limiting
for i in {1..150}; do curl http://localhost:8443/; done

# Check security headers
curl -I https://localhost:8443/
```

---

## Deployment Checklist

- [ ] All fixes implemented
- [ ] Tests passing
- [ ] Security headers present
- [ ] HTTPS enabled
- [ ] Rate limiting working
- [ ] Audit logging enabled
- [ ] Database credentials in env variables
- [ ] CSRF protection enabled
- [ ] Input validation working
- [ ] Error messages generic
- [ ] No debug logging in production
- [ ] Dependencies scanned
- [ ] Ready for production deployment ✅
