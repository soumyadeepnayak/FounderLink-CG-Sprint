package com.founderlink.authservice;

import com.founderlink.authservice.dto.AuthResponse;
import com.founderlink.authservice.dto.LoginRequest;
import com.founderlink.authservice.dto.RegisterRequest;
import com.founderlink.authservice.entity.RefreshToken;
import com.founderlink.authservice.entity.Role;
import com.founderlink.authservice.entity.User;
import com.founderlink.authservice.repository.UserRepository;
import com.founderlink.authservice.security.JwtService;
import com.founderlink.authservice.service.AuthService;
import com.founderlink.authservice.service.RefreshTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;
    @Mock private RefreshTokenService refreshTokenService;

    @InjectMocks
    private AuthService authService;

    private User mockUser;
    private RefreshToken mockRefreshToken;

    @BeforeEach
    void setUp() {
        mockUser = new User();
        mockUser.setFullName("Sumit Gupta");
        mockUser.setEmail("sumit.gupta@founderlink.com");
        mockUser.setPassword("encoded_password");
        mockUser.setRole(Role.ROLE_FOUNDER);

        mockRefreshToken = new RefreshToken();
        mockRefreshToken.setToken("refresh-token-xyz");
        mockRefreshToken.setUser(mockUser);
    }

    @Test
    void register_Success() {
        RegisterRequest request = new RegisterRequest();
        request.setFullName("Sumit Gupta");
        request.setEmail("sumit.gupta@founderlink.com");
        request.setPassword("Sumit@1234");
        request.setRole(Role.ROLE_FOUNDER);

        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encoded_password");
        when(userRepository.save(any(User.class))).thenReturn(mockUser);
        when(jwtService.generateToken(any(User.class))).thenReturn("jwt-token");
        when(refreshTokenService.createRefreshToken(any(User.class))).thenReturn(mockRefreshToken);

        AuthResponse response = authService.register(request);

        assertNotNull(response);
        assertEquals("jwt-token", response.getToken());
        assertEquals("refresh-token-xyz", response.getRefreshToken());
        assertEquals("User registered successfully", response.getMessage());
        assertEquals("sumit.gupta@founderlink.com", response.getEmail());
        assertEquals("ROLE_FOUNDER", response.getRole());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_ThrowsException_WhenEmailAlreadyExists() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("sumit.gupta@founderlink.com");

        when(userRepository.existsByEmail("sumit.gupta@founderlink.com")).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> authService.register(request));
        assertEquals("Email already registered", ex.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void login_Success() {
        LoginRequest request = new LoginRequest();
        request.setEmail("sumit.gupta@founderlink.com");
        request.setPassword("Sumit@1234");

        when(userRepository.findByEmail("sumit.gupta@founderlink.com")).thenReturn(Optional.of(mockUser));
        when(passwordEncoder.matches("Sumit@1234", "encoded_password")).thenReturn(true);
        when(jwtService.generateToken(any(User.class))).thenReturn("jwt-token");
        when(refreshTokenService.createRefreshToken(any(User.class))).thenReturn(mockRefreshToken);

        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("Login successful", response.getMessage());
        assertEquals("sumit.gupta@founderlink.com", response.getEmail());
    }

    @Test
    void login_ThrowsException_WhenUserNotFound() {
        LoginRequest request = new LoginRequest();
        request.setEmail("ghost@founderlink.com");
        request.setPassword("any");

        when(userRepository.findByEmail("ghost@founderlink.com")).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> authService.login(request));
        assertEquals("Invalid email or password", ex.getMessage());
    }

    @Test
    void login_ThrowsException_WhenPasswordWrong() {
        LoginRequest request = new LoginRequest();
        request.setEmail("sumit.gupta@founderlink.com");
        request.setPassword("wrongpassword");

        when(userRepository.findByEmail("sumit.gupta@founderlink.com")).thenReturn(Optional.of(mockUser));
        when(passwordEncoder.matches("wrongpassword", "encoded_password")).thenReturn(false);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> authService.login(request));
        assertEquals("Invalid email or password", ex.getMessage());
    }

    @Test
    void refresh_Success() {
        when(refreshTokenService.findByToken("refresh-token-xyz")).thenReturn(mockRefreshToken);
        doNothing().when(refreshTokenService).verifyExpiration(mockRefreshToken);
        when(jwtService.generateToken(mockUser)).thenReturn("new-jwt-token");

        AuthResponse response = authService.refresh("refresh-token-xyz");

        assertNotNull(response);
        assertEquals("new-jwt-token", response.getToken());
        assertEquals("Token refreshed", response.getMessage());
    }
}
