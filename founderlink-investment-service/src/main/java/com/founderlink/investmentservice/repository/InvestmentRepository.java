package com.founderlink.investmentservice.repository;

import com.founderlink.investmentservice.entity.Investment;
import com.founderlink.investmentservice.entity.InvestmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InvestmentRepository extends JpaRepository<Investment, Long> {
    List<Investment> findByInvestorEmail(String investorEmail);
    List<Investment> findByFounderEmail(String founderEmail);
    List<Investment> findByStartupName(String startupName);
    List<Investment> findByStatus(InvestmentStatus status);
}