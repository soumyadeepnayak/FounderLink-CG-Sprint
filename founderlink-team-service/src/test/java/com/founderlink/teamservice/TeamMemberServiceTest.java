package com.founderlink.teamservice;

import com.founderlink.teamservice.dto.InviteRequest;
import com.founderlink.teamservice.dto.JoinRequest;
import com.founderlink.teamservice.entity.InvitationStatus;
import com.founderlink.teamservice.entity.TeamInvitation;
import com.founderlink.teamservice.entity.TeamMember;
import com.founderlink.teamservice.publisher.TeamEventPublisher;
import com.founderlink.teamservice.repository.TeamInvitationRepository;
import com.founderlink.teamservice.repository.TeamMemberRepository;
import com.founderlink.teamservice.service.TeamMemberService;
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
class TeamMemberServiceTest {

    @Mock private TeamMemberRepository repository;
    @Mock private TeamInvitationRepository invitationRepository;
    @Mock private TeamEventPublisher publisher;

    @InjectMocks
    private TeamMemberService service;

    private TeamInvitation mockInvitation;
    private TeamMember mockMember;
    private InviteRequest mockInviteRequest;
    private JoinRequest mockJoinRequest;

    @BeforeEach
    void setUp() {
        mockInvitation = new TeamInvitation();
        mockInvitation.setId(1L);
        mockInvitation.setStartupName("EduVerse");
        mockInvitation.setMemberEmail("priya.sharma@founderlink.com");
        mockInvitation.setRole("CTO");
        mockInvitation.setStatus(InvitationStatus.PENDING);

        mockMember = new TeamMember();
        mockMember.setId(1L);
        mockMember.setStartupName("EduVerse");
        mockMember.setMemberName("Priya Sharma");
        mockMember.setMemberEmail("priya.sharma@founderlink.com");
        mockMember.setRole("CTO");

        mockInviteRequest = new InviteRequest();
        mockInviteRequest.setStartupName("EduVerse");
        mockInviteRequest.setMemberEmail("priya.sharma@founderlink.com");
        mockInviteRequest.setRole("CTO");

        mockJoinRequest = new JoinRequest();
        mockJoinRequest.setInvitationId(1L);
        mockJoinRequest.setMemberEmail("priya.sharma@founderlink.com");
        mockJoinRequest.setMemberName("Priya Sharma");
        mockJoinRequest.setExperience("5 years in ML");
        mockJoinRequest.setSkills("Java, Python, Kubernetes");
    }

    @Test
    void inviteMember_Success() {
        when(invitationRepository.save(any(TeamInvitation.class))).thenReturn(mockInvitation);

        TeamInvitation result = service.inviteMember(mockInviteRequest);

        assertNotNull(result);
        assertEquals("EduVerse", result.getStartupName());
        assertEquals("priya.sharma@founderlink.com", result.getMemberEmail());
        assertEquals(InvitationStatus.PENDING, result.getStatus());
        verify(invitationRepository).save(any(TeamInvitation.class));
    }

    @Test
    void joinStartup_Success() {
        when(invitationRepository.findById(1L)).thenReturn(Optional.of(mockInvitation));
        when(invitationRepository.save(any(TeamInvitation.class))).thenReturn(mockInvitation);
        when(repository.findByMemberEmail("priya.sharma@founderlink.com")).thenReturn(Optional.empty());
        when(repository.save(any(TeamMember.class))).thenReturn(mockMember);
        doNothing().when(publisher).publishTeamMemberAddedEvent(any());

        TeamMember result = service.joinStartup(mockJoinRequest);

        assertNotNull(result);
        assertEquals("Priya Sharma", result.getMemberName());
        assertEquals("EduVerse", result.getStartupName());
        verify(publisher).publishTeamMemberAddedEvent(any());
    }

    @Test
    void joinStartup_ThrowsWhenInvitationNotFound() {
        when(invitationRepository.findById(99L)).thenReturn(Optional.empty());
        mockJoinRequest.setInvitationId(99L);

        assertThrows(RuntimeException.class, () -> service.joinStartup(mockJoinRequest));
    }

    @Test
    void joinStartup_ThrowsWhenEmailMismatch() {
        mockJoinRequest.setMemberEmail("wrong@founderlink.com");
        when(invitationRepository.findById(1L)).thenReturn(Optional.of(mockInvitation));

        assertThrows(RuntimeException.class, () -> service.joinStartup(mockJoinRequest));
    }

    @Test
    void joinStartup_ThrowsWhenAlreadyMember() {
        when(invitationRepository.findById(1L)).thenReturn(Optional.of(mockInvitation));
        when(invitationRepository.save(any())).thenReturn(mockInvitation);
        when(repository.findByMemberEmail("priya.sharma@founderlink.com")).thenReturn(Optional.of(mockMember));

        assertThrows(RuntimeException.class, () -> service.joinStartup(mockJoinRequest));
    }

    @Test
    void getAllMembers_ReturnsList() {
        when(repository.findAll()).thenReturn(List.of(mockMember));

        List<TeamMember> result = service.getAllMembers();

        assertEquals(1, result.size());
        assertEquals("Priya Sharma", result.get(0).getMemberName());
    }

    @Test
    void getById_Success() {
        when(repository.findById(1L)).thenReturn(Optional.of(mockMember));

        TeamMember result = service.getById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void getById_ThrowsWhenNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.getById(99L));
    }

    @Test
    void getByStartupName_ReturnsList() {
        when(repository.findByStartupName("EduVerse")).thenReturn(List.of(mockMember));

        List<TeamMember> result = service.getByStartupName("EduVerse");

        assertEquals(1, result.size());
    }

    @Test
    void getByEmail_Success() {
        when(repository.findByMemberEmail("priya.sharma@founderlink.com")).thenReturn(Optional.of(mockMember));

        TeamMember result = service.getByEmail("priya.sharma@founderlink.com");

        assertNotNull(result);
        assertEquals("priya.sharma@founderlink.com", result.getMemberEmail());
    }

    @Test
    void getInvitationsByEmail_ReturnsList() {
        when(invitationRepository.findByMemberEmail("priya.sharma@founderlink.com")).thenReturn(List.of(mockInvitation));

        List<TeamInvitation> result = service.getInvitationsByEmail("priya.sharma@founderlink.com");

        assertEquals(1, result.size());
    }

    @Test
    void deleteMember_Success() {
        when(repository.findById(1L)).thenReturn(Optional.of(mockMember));
        doNothing().when(repository).delete(mockMember);

        String result = service.deleteMember(1L);

        assertEquals("Team member deleted successfully", result);
        verify(repository).delete(mockMember);
    }
}
