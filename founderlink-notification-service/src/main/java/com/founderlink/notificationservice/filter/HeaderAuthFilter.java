package com.founderlink.notificationservice.filter;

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

        String userEmail = request.getHeader("X-Authenticated-User");
        String userRole  = request.getHeader("X-User-Role");

        if (userEmail != null && userRole != null) {
            setAuth(userEmail, userRole);
            filterChain.doFilter(request, response);
            return;
        }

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
                } catch (Exception ignored) { }
            }
        }

        filterChain.doFilter(request, response);
    }

    private void setAuth(String email, String role) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(email, null,
                        List.of(new SimpleGrantedAuthority(role))));
    }

    private String extractJsonField(String json, String key) {
        String search = "\"" + key + "\"";
        int idx = json.indexOf(search);
        if (idx < 0) return null;
        int colon = json.indexOf(':', idx + search.length());
        if (colon < 0) return null;
        int vs = colon + 1;
        while (vs < json.length() && json.charAt(vs) == ' ') vs++;
        if (vs >= json.length()) return null;
        if (json.charAt(vs) == '"') {
            int end = json.indexOf('"', vs + 1);
            return end > vs ? json.substring(vs + 1, end) : null;
        }
        int end = json.indexOf(',', vs);
        if (end < 0) end = json.indexOf('}', vs);
        return end > vs ? json.substring(vs, end).trim() : null;
    }

    private String padBase64(String b64) {
        switch (b64.length() % 4) {
            case 2: return b64 + "==";
            case 3: return b64 + "=";
            default: return b64;
        }
    }
}
