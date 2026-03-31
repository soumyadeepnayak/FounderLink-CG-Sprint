package com.founderlink.teamservice.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.founderlink.teamservice.entity.TeamMember;

public interface TeamMemberRepository extends JpaRepository<TeamMember, Long> {
    List<TeamMember> findByStartupName(String startupName);
    Optional<TeamMember> findByMemberEmail(String memberEmail);
    List<TeamMember> findByRole(String role);
}