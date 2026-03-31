package com.founderlink.teamservice.controller;

import com.founderlink.teamservice.dto.InviteRequest;
import com.founderlink.teamservice.dto.JoinRequest;
import com.founderlink.teamservice.entity.TeamInvitation;
import com.founderlink.teamservice.entity.TeamMember;
import com.founderlink.teamservice.service.TeamMemberService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
public class TeamMemberController {

    private final TeamMemberService service;

    public TeamMemberController(TeamMemberService service) { this.service = service; }

    @PostMapping("/invite")
    @PreAuthorize("hasAuthority('ROLE_FOUNDER')")
    public ResponseEntity<TeamInvitation> inviteMember(@Valid @RequestBody InviteRequest request) {
        return new ResponseEntity<>(service.inviteMember(request), HttpStatus.CREATED);
    }

    @PostMapping("/join")
    @PreAuthorize("hasAuthority('ROLE_COFUNDER')")
    public ResponseEntity<TeamMember> joinStartup(@Valid @RequestBody JoinRequest request) {
        return new ResponseEntity<>(service.joinStartup(request), HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<TeamMember>> getAllMembers() {
        return ResponseEntity.ok(service.getAllMembers());
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<TeamMember> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping("/startup/{startupName}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<TeamMember>> getByStartupName(@PathVariable String startupName) {
        return ResponseEntity.ok(service.getByStartupName(startupName));
    }

    @GetMapping("/email/{email}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<TeamMember> getByEmail(@PathVariable String email) {
        return ResponseEntity.ok(service.getByEmail(email));
    }

    @GetMapping("/role/{role}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<TeamMember>> getByRole(@PathVariable String role) {
        return ResponseEntity.ok(service.getByRole(role));
    }

    @GetMapping("/invitations/member/{email}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<TeamInvitation>> getInvitationsByEmail(@PathVariable String email) {
        return ResponseEntity.ok(service.getInvitationsByEmail(email));
    }

    @GetMapping("/invitations/startup/{startupName}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<TeamInvitation>> getInvitationsByStartup(@PathVariable String startupName) {
        return ResponseEntity.ok(service.getInvitationsByStartup(startupName));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_FOUNDER') or hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<String> deleteMember(@PathVariable Long id) {
        return ResponseEntity.ok(service.deleteMember(id));
    }
}