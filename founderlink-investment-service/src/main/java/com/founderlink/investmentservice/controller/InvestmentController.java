package com.founderlink.investmentservice.controller;

import com.founderlink.investmentservice.dto.InvestmentRequest;
import com.founderlink.investmentservice.entity.Investment;
import com.founderlink.investmentservice.entity.InvestmentStatus;
import com.founderlink.investmentservice.service.InvestmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/investments")
public class InvestmentController {

    private final InvestmentService service;

    public InvestmentController(InvestmentService service) { this.service = service; }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_INVESTOR')")
    public ResponseEntity<Investment> createInvestment(@Valid @RequestBody InvestmentRequest request) {
        return new ResponseEntity<>(service.createInvestment(request), HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Investment>> getAllInvestments() {
        return ResponseEntity.ok(service.getAllInvestments());
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Investment> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping("/investor/{email}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Investment>> getByInvestorEmail(@PathVariable String email) {
        return ResponseEntity.ok(service.getByInvestorEmail(email));
    }

    @GetMapping("/founder/{email}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Investment>> getByFounderEmail(@PathVariable String email) {
        return ResponseEntity.ok(service.getByFounderEmail(email));
    }

    @GetMapping("/startup/{startupName}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Investment>> getByStartupName(@PathVariable String startupName) {
        return ResponseEntity.ok(service.getByStartupName(startupName));
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Investment>> getByStatus(@PathVariable InvestmentStatus status) {
        return ResponseEntity.ok(service.getByStatus(status));
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('ROLE_FOUNDER')")
    public ResponseEntity<Investment> approveInvestment(@PathVariable Long id) {
        return ResponseEntity.ok(service.approveInvestment(id));
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAuthority('ROLE_FOUNDER')")
    public ResponseEntity<Investment> rejectInvestment(@PathVariable Long id) {
        return ResponseEntity.ok(service.rejectInvestment(id));
    }

    @PutMapping("/{id}/complete")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Investment> completeInvestment(@PathVariable Long id) {
        return ResponseEntity.ok(service.completeInvestment(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<String> deleteInvestment(@PathVariable Long id) {
        return ResponseEntity.ok(service.deleteInvestment(id));
    }
}