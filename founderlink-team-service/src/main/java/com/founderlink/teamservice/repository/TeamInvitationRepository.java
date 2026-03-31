package com.founderlink.teamservice.repository;

import com.founderlink.teamservice.entity.InvitationStatus;
import com.founderlink.teamservice.entity.TeamInvitation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TeamInvitationRepository extends JpaRepository<TeamInvitation, Long> {
    List<TeamInvitation> findByMemberEmail(String memberEmail);
    List<TeamInvitation> findByStartupName(String startupName);
    List<TeamInvitation> findByStatus(InvitationStatus status);
}