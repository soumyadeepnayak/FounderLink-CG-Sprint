package com.founderlink.startupservice.controller;

import com.founderlink.startupservice.dto.StartupRequest;
import com.founderlink.startupservice.entity.FundingStage;
import com.founderlink.startupservice.entity.Startup;
import com.founderlink.startupservice.service.StartupService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/startups")
public class StartupController {

    private final StartupService service;

    public StartupController(StartupService service) { this.service = service; }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_FOUNDER')")
    public ResponseEntity<Startup> createStartup(@Valid @RequestBody StartupRequest request) {
        return new ResponseEntity<>(service.createStartup(request), HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Startup>> getAllStartups() {
        return ResponseEntity.ok(service.getAllStartups());
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Startup> getStartupById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getStartupById(id));
    }

    @GetMapping("/founder/{email}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Startup>> getByFounderEmail(@PathVariable String email) {
        return ResponseEntity.ok(service.getByFounderEmail(email));
    }

    @GetMapping("/industry/{industry}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Startup>> getByIndustry(@PathVariable String industry) {
        return ResponseEntity.ok(service.getByIndustry(industry));
    }

    @GetMapping("/stage/{stage}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Startup>> getByFundingStage(@PathVariable FundingStage stage) {
        return ResponseEntity.ok(service.getByFundingStage(stage));
    }

    @GetMapping("/name/{startupName}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Startup> getByName(@PathVariable String startupName) {
        return ResponseEntity.ok(service.getByStartupNameExact(startupName));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_FOUNDER')")
    public ResponseEntity<Startup> updateStartup(@PathVariable Long id,
                                                  @Valid @RequestBody StartupRequest request) {
        return ResponseEntity.ok(service.updateStartup(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_FOUNDER')")
    public ResponseEntity<String> deleteStartup(@PathVariable Long id) {
        return ResponseEntity.ok(service.deleteStartup(id));
    }
}