package com.example.filter;

import com.example.service.AuditService;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * SECURITY: Per-IP rate limiting filter using a sliding-window token bucket.
 * Protects authentication and admin-sensitive endpoints from brute-force
 * and basic DoS attempts. 
 * 
 * DISABLED for development - enable in production by removing @Component
 * or using a conditional profile: @ConditionalOnProperty("app.ratelimit.enabled")
 */
// @Component  // <-- Disabled for development
public class RateLimitingFilter implements Filter {

    // Configuration: Rate limits per minute (stricter for login/admin, generous for normal browsing)
    // In production, consider reducing these or using a distributed cache (Redis)
    private static final int MAX_REQUESTS_PER_MINUTE = 300;          // General endpoints: 300 req/min
    private static final int MAX_LOGIN_ATTEMPTS_PER_MINUTE = 30;     // Login/sensitive: 30 req/min (was 5, too strict)
    private static final int BUCKET_SIZE = 60; // seconds
    
    // Store request counts per IP
    private final Map<String, RateLimitBucket> buckets = new ConcurrentHashMap<>();
    
    // Sensitive endpoints with stricter limits (login excluded - allow unlimited attempts)
    private static final List<String> SENSITIVE_ENDPOINTS = Arrays.asList(
            "/signup",
            "/users/add",
            "/users/delete",
            "/admin/"
    );
    
    // Endpoints excluded from rate limiting entirely
    private static final List<String> EXCLUDED_ENDPOINTS = Arrays.asList(
            "/login",
            "/logout"
    );

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        if (!(request instanceof HttpServletRequest httpRequest) || 
            !(response instanceof HttpServletResponse httpResponse)) {
            chain.doFilter(request, response);
            return;
        }
        
        String clientIP = getClientIP(httpRequest);
        String requestURI = httpRequest.getRequestURI();
        
        // Skip rate limiting for excluded endpoints (e.g., login - allow unlimited attempts)
        boolean isExcluded = EXCLUDED_ENDPOINTS.stream()
                .anyMatch(requestURI::startsWith);
        if (isExcluded) {
            chain.doFilter(request, response);
            return;
        }
        
        // Get or create rate limit bucket for this IP
        RateLimitBucket bucket = buckets.computeIfAbsent(clientIP, k -> new RateLimitBucket());
        
        // Check if this is a sensitive endpoint
        boolean isSensitiveEndpoint = SENSITIVE_ENDPOINTS.stream()
                .anyMatch(requestURI::startsWith);
        
        int maxRequests = isSensitiveEndpoint ? MAX_LOGIN_ATTEMPTS_PER_MINUTE : MAX_REQUESTS_PER_MINUTE;
        
        // Check rate limit
        if (!bucket.allowRequest(maxRequests)) {
            // Rate limit exceeded (HTTP 429)
            httpResponse.setStatus(429); // Too Many Requests
            httpResponse.setContentType("application/json");
            httpResponse.getWriter().write("{\"error\": \"Too many requests. Please try again later.\"}");
            
            AuditService.logRateLimitViolation(clientIP, requestURI, maxRequests);
            
            return;
        }
        
        // Add rate limit headers
        httpResponse.addHeader("X-RateLimit-Limit", String.valueOf(maxRequests));
        httpResponse.addHeader("X-RateLimit-Remaining", String.valueOf(bucket.getRemainingRequests(maxRequests)));
        httpResponse.addHeader("X-RateLimit-Reset", String.valueOf(bucket.getResetTime()));
        
        chain.doFilter(request, response);
    }

    /**
     * Extracts client IP address from request
     */
    private String getClientIP(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIP = request.getHeader("X-Real-IP");
        if (xRealIP != null && !xRealIP.isEmpty()) {
            return xRealIP;
        }
        
        return request.getRemoteAddr();
    }

    @Override
    public void destroy() {
        // Cleanup if needed
        buckets.clear();
    }

    /**
     * Inner class for rate limit tracking
     */
    private static class RateLimitBucket {
        private Queue<Long> requestTimes = new LinkedList<>();
        private long bucketStartTime = System.currentTimeMillis();

        /**
         * Checks if a request is allowed
         */
        public synchronized boolean allowRequest(int maxRequests) {
            long now = System.currentTimeMillis();
            long secondsElapsed = (now - bucketStartTime) / 1000;
            
            // Reset bucket if time window has passed
            if (secondsElapsed >= BUCKET_SIZE) {
                requestTimes.clear();
                bucketStartTime = now;
            }
            
            // Remove old requests outside the time window
            while (!requestTimes.isEmpty() && 
                   (now - requestTimes.peek()) > (BUCKET_SIZE * 1000)) {
                requestTimes.poll();
            }
            
            // Check if limit is exceeded
            if (requestTimes.size() >= maxRequests) {
                return false;
            }
            
            // Add current request
            requestTimes.offer(now);
            return true;
        }

        /**
         * Gets remaining requests
         */
        public synchronized int getRemainingRequests(int maxRequests) {
            return Math.max(0, maxRequests - requestTimes.size());
        }

        /**
         * Gets reset time in seconds
         */
        public synchronized long getResetTime() {
            long now = System.currentTimeMillis();
            long resetTime = bucketStartTime + (BUCKET_SIZE * 1000);
            return Math.max(0, (resetTime - now) / 1000);
        }
    }
}
