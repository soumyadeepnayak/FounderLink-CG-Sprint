package com.founderlink.teamservice.service;

import com.founderlink.teamservice.dto.InviteRequest;
import com.founderlink.teamservice.dto.JoinRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.founderlink.teamservice.entity.InvitationStatus;
import com.founderlink.teamservice.entity.TeamInvitation;
import com.founderlink.teamservice.entity.TeamMember;
import com.founderlink.teamservice.event.TeamMemberAddedEvent;
import com.founderlink.teamservice.publisher.TeamEventPublisher;
import com.founderlink.teamservice.repository.TeamInvitationRepository;
import com.founderlink.teamservice.repository.TeamMemberRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TeamMemberService {

    private static final Logger log = LoggerFactory.getLogger(TeamMemberService.class);

    private final TeamMemberRepository repository;
    private final TeamInvitationRepository invitationRepository;
    private final TeamEventPublisher publisher;

    public TeamMemberService(TeamMemberRepository repository,
                              TeamInvitationRepository invitationRepository,
                              TeamEventPublisher publisher) {
        this.repository = repository;
        this.invitationRepository = invitationRepository;
        this.publisher = publisher;
    }

    // Invite: evict email invitation cache
    @CacheEvict(value = "invitationsByEmail", key = "#request.memberEmail")
    public TeamInvitation inviteMember(InviteRequest request) {
        log.info("Inviting member: email={}, startup={}, role={}",
                request.getMemberEmail(), request.getStartupName(), request.getRole());
        TeamInvitation invitation = new TeamInvitation();
        invitation.setStartupName(request.getStartupName());
        invitation.setMemberEmail(request.getMemberEmail());
        invitation.setRole(request.getRole());
        invitation.setStatus(InvitationStatus.PENDING);
        return invitationRepository.save(invitation);
    }

    // Join: add member and evict team caches
    @Caching(evict = {
        @CacheEvict(value = "teamMembers",          allEntries = true),
        @CacheEvict(value = "teamMembersByStartup", allEntries = true),
        @CacheEvict(value = "invitationsByEmail",   allEntries = true)
    })
    public TeamMember joinStartup(JoinRequest request) {
        log.info("Member joining startup: email={}, invitationId={}",
                request.getMemberEmail(), request.getInvitationId());
        TeamInvitation invitation = invitationRepository.findById(request.getInvitationId())
                .orElseThrow(() -> new RuntimeException("Invitation not found: " + request.getInvitationId()));

        if (!invitation.getMemberEmail().equalsIgnoreCase(request.getMemberEmail())) {
            throw new RuntimeException("Email does not match the invitation");
        }
        if (invitation.getStatus() != InvitationStatus.PENDING) {
            throw new RuntimeException("Invitation is no longer pending");
        }

        invitation.setStatus(InvitationStatus.ACCEPTED);
        invitationRepository.save(invitation);

        repository.findByMemberEmail(request.getMemberEmail()).ifPresent(m -> {
            throw new RuntimeException("Already a team member: " + request.getMemberEmail());
        });

        TeamMember member = new TeamMember();
        member.setStartupName(invitation.getStartupName());
        member.setMemberName(request.getMemberName());
        member.setMemberEmail(request.getMemberEmail());
        member.setRole(invitation.getRole());
        member.setExperience(request.getExperience());
        member.setSkills(request.getSkills());

        TeamMember saved = repository.save(member);
        log.info("Team member added: id={}, name={}, startup={}",
                saved.getId(), saved.getMemberName(), saved.getStartupName());

        publisher.publishTeamMemberAddedEvent(new TeamMemberAddedEvent(
                saved.getStartupName(), saved.getMemberName(),
                saved.getMemberEmail(), saved.getRole()
        ));

        return saved;
    }

    @Cacheable(value = "teamMembers", key = "'all'")
    public List<TeamMember> getAllMembers() { return repository.findAll(); }

    @Cacheable(value = "teamMemberById", key = "#id")
    public TeamMember getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Team member not found: " + id));
    }

    @Cacheable(value = "teamMembersByStartup", key = "#startupName")
    public List<TeamMember> getByStartupName(String startupName) {
        return repository.findByStartupName(startupName);
    }

    @Cacheable(value = "teamMemberByEmail", key = "#email")
    public TeamMember getByEmail(String email) {
        return repository.findByMemberEmail(email)
                .orElseThrow(() -> new RuntimeException("Team member not found: " + email));
    }

    public List<TeamMember> getByRole(String role) { return repository.findByRole(role); }

    @Cacheable(value = "invitationsByEmail", key = "#email")
    public List<TeamInvitation> getInvitationsByEmail(String email) {
        return invitationRepository.findByMemberEmail(email);
    }

    public List<TeamInvitation> getInvitationsByStartup(String startupName) {
        return invitationRepository.findByStartupName(startupName);
    }

    @Caching(evict = {
        @CacheEvict(value = "teamMemberById",       key = "#id"),
        @CacheEvict(value = "teamMembers",          allEntries = true),
        @CacheEvict(value = "teamMembersByStartup", allEntries = true),
        @CacheEvict(value = "teamMemberByEmail",    allEntries = true)
    })
    public String deleteMember(Long id) {
        log.info("Deleting team member id={}", id);
        repository.delete(getById(id));
        return "Team member deleted successfully";
    }
}