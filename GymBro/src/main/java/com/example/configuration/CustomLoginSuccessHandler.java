package com.example.configuration;

import com.example.service.AuditService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Collection;

/** Redirects users to the appropriate dashboard based on their role after a successful login. */
@Component
public class CustomLoginSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        AuditService.logAuthenticationSuccess(authentication.getName(), request.getRemoteAddr());

        if (authorities.stream().anyMatch(a -> a.getAuthority().equals("ADMIN"))) {
            response.sendRedirect("/admin/dashboard");
        } else if (authorities.stream().anyMatch(a -> a.getAuthority().equals("ATHLETE"))) {
            response.sendRedirect("/athlete/dashboard");
        } else {
            response.sendRedirect("/");
        }
    }
}
