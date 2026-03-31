package com.founderlink.investmentservice.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "investments")
public class Investment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String investorName;

    @Column(nullable = false)
    private String investorEmail;

    @Column(nullable = false)
    private String startupName;

    @Column(nullable = false)
    private String founderEmail;

    @Column(nullable = false)
    private Double amountOffered;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InvestmentStatus status = InvestmentStatus.PENDING;

    private String notes;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() { this.createdAt = LocalDateTime.now(); }

    public Investment() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getInvestorName() { return investorName; }
    public void setInvestorName(String investorName) { this.investorName = investorName; }
    public String getInvestorEmail() { return investorEmail; }
    public void setInvestorEmail(String investorEmail) { this.investorEmail = investorEmail; }
    public String getStartupName() { return startupName; }
    public void setStartupName(String startupName) { this.startupName = startupName; }
    public String getFounderEmail() { return founderEmail; }
    public void setFounderEmail(String founderEmail) { this.founderEmail = founderEmail; }
    public Double getAmountOffered() { return amountOffered; }
    public void setAmountOffered(Double amountOffered) { this.amountOffered = amountOffered; }
    public InvestmentStatus getStatus() { return status; }
    public void setStatus(InvestmentStatus status) { this.status = status; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}