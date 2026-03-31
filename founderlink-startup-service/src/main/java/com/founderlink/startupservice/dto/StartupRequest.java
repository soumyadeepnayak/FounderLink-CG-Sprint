package com.founderlink.startupservice.dto;

import com.founderlink.startupservice.entity.FundingStage;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class StartupRequest {

    @NotBlank(message = "Startup name is required")
    @Size(min = 2, max = 100, message = "Startup name must be between 2 and 100 characters")
    private String startupName;

    @NotBlank(message = "Industry is required")
    @Size(max = 100, message = "Industry must not exceed 100 characters")
    private String industry;

    @NotNull(message = "Funding stage is required")
    private FundingStage fundingStage;

    @NotBlank(message = "Description is required")
    @Size(min = 10, max = 1000, message = "Description must be between 10 and 1000 characters")
    private String description;

    @Email(message = "Invalid founder email")
    @NotBlank(message = "Founder email is required")
    private String founderEmail;

    @NotNull(message = "Funding goal is required")
    @Positive(message = "Funding goal must be a positive amount")
    private Double fundingGoal;

    @Size(max = 150, message = "Location must not exceed 150 characters")
    private String location;

    public StartupRequest() {}

    public String getStartupName() { return startupName; }
    public void setStartupName(String startupName) { this.startupName = startupName; }
    public String getIndustry() { return industry; }
    public void setIndustry(String industry) { this.industry = industry; }
    public FundingStage getFundingStage() { return fundingStage; }
    public void setFundingStage(FundingStage fundingStage) { this.fundingStage = fundingStage; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getFounderEmail() { return founderEmail; }
    public void setFounderEmail(String founderEmail) { this.founderEmail = founderEmail; }
    public Double getFundingGoal() { return fundingGoal; }
    public void setFundingGoal(Double fundingGoal) { this.fundingGoal = fundingGoal; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
}