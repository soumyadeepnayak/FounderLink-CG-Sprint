package com.founderlink.apigateway;

import com.founderlink.apigateway.util.JwtUtil;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    private static final String SECRET = "founderlinkSecretKeyFounderlinkSecretKey123456";

    private String generateToken(String email, String role) {
        return Jwts.builder()
                .setSubject(email)
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 86400000L))
                .signWith(io.jsonwebtoken.security.Keys.hmacShaKeyFor(SECRET.getBytes()),
                        SignatureAlgorithm.HS256)
                .compact();
    }

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", SECRET);
    }

    @Test
    void extractUsername_ReturnsEmail() {
        String token = generateToken("sumit.gupta@founderlink.com", "ROLE_FOUNDER");

        String email = jwtUtil.extractUsername(token);

        assertEquals("sumit.gupta@founderlink.com", email);
    }

    @Test
    void extractRole_ReturnsRole() {
        String token = generateToken("rahul.mehta@founderlink.com", "ROLE_INVESTOR");

        String role = jwtUtil.extractRole(token);

        assertEquals("ROLE_INVESTOR", role);
    }

    @Test
    void isTokenValid_ReturnsTrueForValidToken() {
        String token = generateToken("priya.sharma@founderlink.com", "ROLE_COFUNDER");

        assertTrue(jwtUtil.isTokenValid(token));
    }

    @Test
    void isTokenValid_ReturnsFalseForInvalidToken() {
        assertFalse(jwtUtil.isTokenValid("this.is.not.a.real.token"));
    }

    @Test
    void isTokenValid_ReturnsFalseForTamperedToken() {
        String token = generateToken("sumit.gupta@founderlink.com", "ROLE_FOUNDER");
        String tampered = token.substring(0, token.length() - 4) + "XXXX";

        assertFalse(jwtUtil.isTokenValid(tampered));
    }

    @Test
    void extractAllClaims_ReturnsCorrectSubject() {
        String token = generateToken("arjun.singh@founderlink.com", "ROLE_ADMIN");

        String subject = jwtUtil.extractAllClaims(token).getSubject();

        assertEquals("arjun.singh@founderlink.com", subject);
    }
}
