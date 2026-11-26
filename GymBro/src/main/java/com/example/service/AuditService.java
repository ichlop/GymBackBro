package com.example.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * SECURITY: Audit logging for security-relevant events (authentication,
 * authorization failures, admin actions, rate limiting). Uses a dedicated
 * SLF4J logger rather than System.out/err so output respects the
 * application's configured logging levels/appenders. All free-text fields
 * are sanitized to prevent log injection (CRLF/control-character smuggling).
 */
public final class AuditService {

    private static final Logger log = LoggerFactory.getLogger("AUDIT");

    private AuditService() {
    }

    public static void logAuthenticationSuccess(String username, String ipAddress) {
        log.info("AUTH_SUCCESS user={} ip={}", sanitizeLog(username), sanitizeLog(ipAddress));
    }

    public static void logAuthenticationFailure(String username, String ipAddress, String reason) {
        log.warn("AUTH_FAILURE user={} ip={} reason={}", sanitizeLog(username), sanitizeLog(ipAddress), sanitizeLog(reason));
    }

    public static void logUnauthorizedAccess(String username, String endpoint, String ipAddress) {
        log.warn("UNAUTHORIZED user={} endpoint={} ip={}", sanitizeLog(username), sanitizeLog(endpoint), sanitizeLog(ipAddress));
    }

    public static void logDataModification(String username, String action, String entityType, String entityId, String ipAddress) {
        log.info("DATA_MODIFICATION user={} action={} entity={} id={} ip={}",
                sanitizeLog(username), sanitizeLog(action), sanitizeLog(entityType), sanitizeLog(entityId), sanitizeLog(ipAddress));
    }

    public static void logRateLimitViolation(String ipAddress, String endpoint, int attemptCount) {
        log.warn("RATE_LIMIT ip={} endpoint={} attempts={}", sanitizeLog(ipAddress), sanitizeLog(endpoint), attemptCount);
    }

    public static void logAdminAction(String adminUsername, String action, String details, String ipAddress) {
        log.info("ADMIN_ACTION admin={} action={} details={} ip={}",
                sanitizeLog(adminUsername), sanitizeLog(action), sanitizeLog(details), sanitizeLog(ipAddress));
    }

    /** Removes newlines/control characters that could be used for log injection, and caps length. */
    private static String sanitizeLog(String input) {
        if (input == null) {
            return "null";
        }
        String cleaned = input
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t")
                .replaceAll("[^a-zA-Z0-9._:/@\\-]", "_");
        return cleaned.substring(0, Math.min(100, cleaned.length()));
    }
}
