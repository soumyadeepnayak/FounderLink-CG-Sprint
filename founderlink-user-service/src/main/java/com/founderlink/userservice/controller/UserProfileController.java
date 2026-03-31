package com.founderlink.userservice.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.founderlink.userservice.dto.UserProfileRequest;
import com.founderlink.userservice.entity.UserProfile;
import com.founderlink.userservice.service.UserProfileService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserProfileController {

    private final UserProfileService service;

    public UserProfileController(UserProfileService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserProfile> createProfile(@Valid @RequestBody UserProfileRequest request) {
        return new ResponseEntity<>(service.createProfile(request), HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<UserProfile>> getAllProfiles() {
        return ResponseEntity.ok(service.getAllProfiles());
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserProfile> getProfileById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getProfileById(id));
    }

    @GetMapping("/email/{email}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserProfile> getProfileByEmail(@PathVariable String email) {
        return ResponseEntity.ok(service.getProfileByEmail(email));
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserProfile> updateProfile(@PathVariable Long id,
                                                     @Valid @RequestBody UserProfileRequest request) {
        return ResponseEntity.ok(service.updateProfile(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<String> deleteProfile(@PathVariable Long id) {
        return ResponseEntity.ok(service.deleteProfile(id));
    }
}