package com.founderlink.startupservice.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

/**
 * Accepts authentication from two sources (in priority order):
 *  1. X-Authenticated-User / X-User-Role  — injected by the API Gateway (production path)
 *  2. Authorization: Bearer <jwt>          — direct access for Swagger / testing
 */
@Component
public class HeaderAuthFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            filterChain.doFilter(request, response);
            return;
        }

        // --- Path 1: gateway headers ---
        String userEmail = request.getHeader("X-Authenticated-User");
        String userRole  = request.getHeader("X-User-Role");

        if (userEmail != null && userRole != null) {
            setAuth(userEmail, userRole);
            filterChain.doFilter(request, response);
            return;
        }

        // --- Path 2: direct Bearer JWT (Swagger / local testing) ---
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            String[] parts = token.split("\\.");
            if (parts.length == 3) {
                try {
                    byte[] payloadBytes = Base64.getUrlDecoder().decode(padBase64(parts[1]));
                    String payload = new String(payloadBytes, StandardCharsets.UTF_8);
                    String email = extractJsonField(payload, "sub");
                    String role  = extractJsonField(payload, "role");
                    if (email != null && role != null) {
                        setAuth(email, role);
                    }
                } catch (Exception ignored) {
                    // malformed token — leave SecurityContext empty, Spring Security will return 401
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    private void setAuth(String email, String role) {
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(
                        email, null,
                        List.of(new SimpleGrantedAuthority(role))
                );
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    /** Naive JSON string field extractor — sufficient for flat JWT payloads. */
    private String extractJsonField(String json, String key) {
        String search = "\"" + key + "\"";
        int idx = json.indexOf(search);
        if (idx < 0) return null;
        int colon = json.indexOf(':', idx + search.length());
        if (colon < 0) return null;
        int valueStart = colon + 1;
        while (valueStart < json.length() && json.charAt(valueStart) == ' ') valueStart++;
        if (valueStart >= json.length()) return null;
        if (json.charAt(valueStart) == '"') {
            int end = json.indexOf('"', valueStart + 1);
            return end > valueStart ? json.substring(valueStart + 1, end) : null;
        }
        int end = json.indexOf(',', valueStart);
        if (end < 0) end = json.indexOf('}', valueStart);
        return end > valueStart ? json.substring(valueStart, end).trim() : null;
    }

    private String padBase64(String base64) {
        switch (base64.length() % 4) {
            case 2: return base64 + "==";
            case 3: return base64 + "=";
            default: return base64;
        }
    }
}
