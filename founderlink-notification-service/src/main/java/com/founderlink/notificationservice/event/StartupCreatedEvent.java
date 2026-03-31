package com.founderlink.notificationservice.event;

import java.io.Serializable;

public class StartupCreatedEvent implements Serializable {

    private Long startupId;
    private String founderEmail;
    private String industry;
    private Double fundingGoal;

    public StartupCreatedEvent() {}

    public Long getStartupId() { return startupId; }
    public void setStartupId(Long startupId) { this.startupId = startupId; }
    public String getFounderEmail() { return founderEmail; }
    public void setFounderEmail(String founderEmail) { this.founderEmail = founderEmail; }
    public String getIndustry() { return industry; }
    public void setIndustry(String industry) { this.industry = industry; }
    public Double getFundingGoal() { return fundingGoal; }
    public void setFundingGoal(Double fundingGoal) { this.fundingGoal = fundingGoal; }
}