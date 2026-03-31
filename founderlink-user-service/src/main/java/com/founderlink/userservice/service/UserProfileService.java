package com.founderlink.userservice.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import com.founderlink.userservice.dto.UserProfileRequest;
import com.founderlink.userservice.entity.UserProfile;
import com.founderlink.userservice.repository.UserProfileRepository;

@Service
public class UserProfileService {

    private static final Logger log = LoggerFactory.getLogger(UserProfileService.class);

    private final UserProfileRepository repository;

    public UserProfileService(UserProfileRepository repository) {
        this.repository = repository;
    }

    // No cache on create — evict the "all users" list so next call reloads it
    @CacheEvict(value = "users", allEntries = true)
    public UserProfile createProfile(UserProfileRequest request) {
        log.info("Creating user profile for email: {}", request.getEmail());
        if (repository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Profile already exists for this email");
        }

        UserProfile profile = new UserProfile();
        profile.setFullName(request.getFullName());
        profile.setEmail(request.getEmail());
        profile.setRole(request.getRole());
        profile.setPhone(request.getPhone());
        profile.setCity(request.getCity());
        profile.setBio(request.getBio());
        profile.setSkills(request.getSkills());
        profile.setLinkedinUrl(request.getLinkedinUrl());

        return repository.save(profile);
    }

    @Cacheable(value = "users", key = "'all'")
    public List<UserProfile> getAllProfiles() {
        return repository.findAll();
    }

    @Cacheable(value = "userById", key = "#id")
    public UserProfile getProfileById(Long id) {
        log.debug("Fetching user profile by id: {}", id);
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Profile not found with id: " + id));
    }

    @Cacheable(value = "userByEmail", key = "#email")
    public UserProfile getProfileByEmail(String email) {
        log.debug("Fetching user profile by email: {}", email);
        return repository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Profile not found with email: " + email));
    }

    // Update: refresh caches for this specific entry
    @Caching(
        put  = { @CachePut(value = "userById", key = "#id") },
        evict = {
            @CacheEvict(value = "userByEmail", key = "#result.email"),
            @CacheEvict(value = "users", allEntries = true)
        }
    )
    public UserProfile updateProfile(Long id, UserProfileRequest request) {
        UserProfile profile = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Profile not found with id: " + id));

        profile.setFullName(request.getFullName());
        profile.setEmail(request.getEmail());
        profile.setRole(request.getRole());
        profile.setPhone(request.getPhone());
        profile.setCity(request.getCity());
        profile.setBio(request.getBio());
        profile.setSkills(request.getSkills());
        profile.setLinkedinUrl(request.getLinkedinUrl());

        return repository.save(profile);
    }

    // Delete: evict all related caches
    @Caching(evict = {
        @CacheEvict(value = "userById",    key = "#id"),
        @CacheEvict(value = "users",       allEntries = true),
        @CacheEvict(value = "userByEmail", allEntries = true)
    })
    public String deleteProfile(Long id) {
        UserProfile profile = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Profile not found with id: " + id));

        repository.delete(profile);
        log.info("User profile deleted: id={}", id);
        return "Profile deleted successfully";
    }
}