package com.founderlink.userservice;

import com.founderlink.userservice.dto.UserProfileRequest;
import com.founderlink.userservice.entity.UserProfile;
import com.founderlink.userservice.repository.UserProfileRepository;
import com.founderlink.userservice.service.UserProfileService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserProfileServiceTest {

    @Mock private UserProfileRepository repository;

    @InjectMocks
    private UserProfileService service;

    private UserProfile mockProfile;
    private UserProfileRequest mockRequest;

    @BeforeEach
    void setUp() {
        mockProfile = new UserProfile();
        mockProfile.setId(1L);
        mockProfile.setFullName("Sumit Gupta");
        mockProfile.setEmail("sumit.gupta@founderlink.com");
        mockProfile.setRole("ROLE_FOUNDER");
        mockProfile.setCity("Bengaluru");

        mockRequest = new UserProfileRequest();
        mockRequest.setFullName("Sumit Gupta");
        mockRequest.setEmail("sumit.gupta@founderlink.com");
        mockRequest.setRole("ROLE_FOUNDER");
        mockRequest.setPhone("+91-9876543210");
        mockRequest.setCity("Bengaluru");
        mockRequest.setBio("Serial entrepreneur");
        mockRequest.setSkills("Java, Spring Boot");
        mockRequest.setLinkedinUrl("https://linkedin.com/in/sumitgupta");
    }

    @Test
    void createProfile_Success() {
        when(repository.existsByEmail("sumit.gupta@founderlink.com")).thenReturn(false);
        when(repository.save(any(UserProfile.class))).thenReturn(mockProfile);

        UserProfile result = service.createProfile(mockRequest);

        assertNotNull(result);
        assertEquals("Sumit Gupta", result.getFullName());
        assertEquals("sumit.gupta@founderlink.com", result.getEmail());
        verify(repository).save(any(UserProfile.class));
    }

    @Test
    void createProfile_ThrowsWhenEmailExists() {
        when(repository.existsByEmail("sumit.gupta@founderlink.com")).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.createProfile(mockRequest));
        assertEquals("Profile already exists for this email", ex.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    void getAllProfiles_ReturnsList() {
        when(repository.findAll()).thenReturn(List.of(mockProfile));

        List<UserProfile> result = service.getAllProfiles();

        assertEquals(1, result.size());
        assertEquals("Sumit Gupta", result.get(0).getFullName());
    }

    @Test
    void getProfileById_Success() {
        when(repository.findById(1L)).thenReturn(Optional.of(mockProfile));

        UserProfile result = service.getProfileById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void getProfileById_ThrowsWhenNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.getProfileById(99L));
    }

    @Test
    void getProfileByEmail_Success() {
        when(repository.findByEmail("sumit.gupta@founderlink.com")).thenReturn(Optional.of(mockProfile));

        UserProfile result = service.getProfileByEmail("sumit.gupta@founderlink.com");

        assertNotNull(result);
        assertEquals("sumit.gupta@founderlink.com", result.getEmail());
    }

    @Test
    void getProfileByEmail_ThrowsWhenNotFound() {
        when(repository.findByEmail("ghost@founderlink.com")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.getProfileByEmail("ghost@founderlink.com"));
    }

    @Test
    void deleteProfile_Success() {
        when(repository.findById(1L)).thenReturn(Optional.of(mockProfile));
        doNothing().when(repository).delete(mockProfile);

        String result = service.deleteProfile(1L);

        assertEquals("Profile deleted successfully", result);
        verify(repository).delete(mockProfile);
    }

    @Test
    void deleteProfile_ThrowsWhenNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.deleteProfile(99L));
    }
}
