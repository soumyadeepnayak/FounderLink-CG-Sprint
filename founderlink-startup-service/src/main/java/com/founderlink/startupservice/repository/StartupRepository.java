package com.founderlink.startupservice.repository;

import com.founderlink.startupservice.entity.FundingStage;
import com.founderlink.startupservice.entity.Startup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StartupRepository extends JpaRepository<Startup, Long> {
    List<Startup> findByFounderEmail(String founderEmail);
    List<Startup> findByIndustry(String industry);
    List<Startup> findByFundingStage(FundingStage fundingStage);
    Optional<Startup> findByStartupName(String startupName);
}