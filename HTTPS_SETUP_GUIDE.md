# 🔐 HTTPS/TLS Setup Guide for GymBro

## Overview

This guide covers setting up HTTPS/TLS for the GymBro backend application. HTTPS is critical for protecting data in transit.

## Prerequisites

- Java 17+ (for keytool)
- OpenSSL (for certificate generation)
- Spring Boot 3.x

## Step 1: Generate Self-Signed Certificate (Development)

For development/testing, generate a self-signed certificate:

```bash
# Generate keystore with self-signed certificate valid for 365 days
keytool -genkeypair \
  -alias tomcat \
  -keyalg RSA \
  -keysize 2048 \
  -keystore keystore.p12 \
  -storetype PKCS12 \
  -storepass gymbro2024 \
  -keypass gymbro2024 \
  -validity 365 \
  -dname "CN=localhost,OU=GymBro,O=GymBro,C=GR"
```

**Parameters:**
- `-alias tomcat`: Certificate alias (used by Spring Boot)
- `-keyalg RSA`: RSA encryption algorithm
- `-keysize 2048`: 2048-bit key (industry standard)
- `-validity 365`: Certificate valid for 1 year
- `-dname`: Certificate distinguished name

## Step 2: For Production (CA-signed Certificate)

For production, obtain a certificate from a trusted Certificate Authority:

```bash
# 1. Generate private key
openssl genrsa -out private.key 2048

# 2. Create certificate signing request
openssl req -new -key private.key -out gymbro.csr \
  -subj "/C=GR/ST=Athens/L=Athens/O=GymBro/CN=yourdomain.com"

# 3. Get certificate from CA (using gymbro.csr)

# 4. Convert CA certificate to PKCS12 format
openssl pkcs12 -export \
  -in gymbro.crt \
  -inkey private.key \
  -out keystore.p12 \
  -name tomcat \
  -passout pass:your_password
```

## Step 3: Place Certificate in Application

```bash
# Copy keystore to Spring Boot resources
cp keystore.p12 src/main/resources/keystore.p12
```

## Step 4: Configure Spring Boot (application.properties)

Add the following to `application.properties`:

```properties
# HTTPS Configuration
server.ssl.enabled=true
server.ssl.key-store=classpath:keystore.p12
server.ssl.key-store-type=PKCS12
server.ssl.key-store-password=${KEYSTORE_PASSWORD:gymbro2024}
server.ssl.key-alias=tomcat
server.ssl.key-password=${KEY_PASSWORD:gymbro2024}

# Use HTTPS port (default is 8443)
server.port=8443

# Force HTTP to HTTPS redirect
server.http2.enabled=true

# Session security
server.servlet.session.cookie.secure=true
server.servlet.session.cookie.http-only=true
```

**Or using environment variables:**

```properties
server.ssl.enabled=true
server.ssl.key-store=file:${keystore.path:/path/to/keystore.p12}
server.ssl.key-store-type=PKCS12
server.ssl.key-store-password=${KEYSTORE_PASSWORD}
server.ssl.key-alias=${KEY_ALIAS:tomcat}
server.ssl.key-password=${KEY_PASSWORD}
```

## Step 5: HTTP to HTTPS Redirect (Production)

Create a configuration to redirect HTTP to HTTPS:

```java
@Configuration
public class HttpRedirectConfig {
    
    @Bean
    public EmbeddedServletContainerCustomizer containerCustomizer() {
        return container -> {
            if (container instanceof TomcatServletWebServerFactory tomcat) {
                Connector connector = new Connector("org.apache.coyote.http11.Http11NioProtocol");
                connector.setScheme("http");
                connector.setPort(8080);
                connector.setRedirectPort(8443);
                tomcat.addAdditionalTomcatConnectors(connector);
            }
        };
    }
}
```

## Step 6: Configure Environment Variables

Create `.env` file:

```bash
KEYSTORE_PASSWORD=gymbro2024
KEY_PASSWORD=gymbro2024
KEY_ALIAS=tomcat
```

## Step 7: Update Flutter App

Update `lib/config/app_config.dart`:

```dart
static String get baseUrl {
  final env = dotenv.env['API_BASE_URL'] ?? 'https://localhost:8443';
  return env;
}
```

Update `.env` in Flutter app:

```
API_BASE_URL=https://yourdomain.com:8443
```

## Testing HTTPS

### Test with curl:

```bash
# Ignore self-signed certificate (development only)
curl -k https://localhost:8443/

# With certificate verification
curl --cacert ca-cert.crt https://localhost:8443/
```

### Test with HTTP Client:

```bash
# Test with browser (development)
# Accept the security warning for self-signed certificate
https://localhost:8443/

# Test with Postman
# Disable SSL verification for development
# Settings → General → SSL Certificate Verification → OFF
```

### Verify HTTPS Configuration:

```bash
# Check SSL certificate details
openssl s_client -connect localhost:8443

# Check security headers
curl -I https://localhost:8443/
```

## Troubleshooting

### Certificate not found
```
Error: java.io.FileNotFoundException: src/main/resources/keystore.p12
```
**Solution:** Ensure keystore.p12 is in `src/main/resources/` directory

### Invalid password
```
Error: Keystore was tampered with, or password was incorrect
```
**Solution:** Verify `KEYSTORE_PASSWORD` matches the keystore creation password

### Port already in use
```
Error: Address already in use: bind
```
**Solution:** 
```bash
# Kill process using port 8443
lsof -i :8443
kill -9 <PID>
```

### Certificate expired
```
Error: sun.security.validator.ValidatorException: PKIX path building failed
```
**Solution:** Regenerate certificate with longer validity period

### HTTPS only in browser but curl fails
```
Error: SSL: CERTIFICATE_VERIFY_FAILED
```
**Solution:** Use `-k` flag with curl for self-signed certificates (development only)

## Security Best Practices

### ✅ DO:
- ✅ Use strong passwords for keystores
- ✅ Use 2048-bit or higher RSA keys
- ✅ Renew certificates before expiration
- ✅ Store keystore.p12 securely (not in version control)
- ✅ Use environment variables for passwords
- ✅ Enable HTTP/2 for better performance
- ✅ Set secure session cookies
- ✅ Force HTTPS redirects in production

### ❌ DON'T:
- ❌ Commit keystore.p12 to version control
- ❌ Use hardcoded passwords
- ❌ Use self-signed certificates in production (for public access)
- ❌ Use weak key sizes (<2048 bits)
- ❌ Disable certificate verification in production
- ❌ Use HTTP in production

## Certificate Renewal

### 30 days before expiration:
```bash
# Check certificate expiration
keytool -list -v -keystore keystore.p12 -storepass gymbro2024 | grep "until"

# Generate new certificate (follow Production steps)
# Test in staging environment
# Deploy to production with zero downtime
```

## Additional Resources

- [Spring Boot SSL Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/howto.html#howto.webserver.configure-ssl)
- [OWASP Transport Layer Protection](https://owasp.org/www-community/Transport_Layer_Protection_Cheat_Sheet)
- [Let's Encrypt (Free SSL)](https://letsencrypt.org/)
- [SSL Labs Best Practices](https://github.com/ssllabs/research/wiki/SSL-and-TLS-Deployment-Best-Practices)

## Verification Checklist

- [ ] Keystore file created (keystore.p12)
- [ ] Spring Boot configuration updated
- [ ] Environment variables set
- [ ] HTTPS accessible on https://localhost:8443
- [ ] HTTP redirects to HTTPS (production)
- [ ] Security headers present
- [ ] Flutter app uses HTTPS endpoint
- [ ] Secure session cookies enabled
- [ ] Certificate valid and not expired
- [ ] All endpoints use HTTPS

---

**Status**: Ready for implementation  
**Timeline**: 1-2 hours for setup  
**Priority**: CRITICAL - Do before any public deployment
