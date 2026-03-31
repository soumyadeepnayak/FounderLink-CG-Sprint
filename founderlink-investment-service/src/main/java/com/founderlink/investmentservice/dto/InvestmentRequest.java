package com.founderlink.investmentservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class InvestmentRequest {

    @NotBlank(message = "Investor name is required")
    @Size(min = 2, max = 100, message = "Investor name must be between 2 and 100 characters")
    private String investorName;

    @Email(message = "Invalid investor email")
    @NotBlank(message = "Investor email is required")
    private String investorEmail;

    @NotBlank(message = "Startup name is required")
    @Size(max = 100, message = "Startup name must not exceed 100 characters")
    private String startupName;

    @Email(message = "Invalid founder email")
    @NotBlank(message = "Founder email is required")
    private String founderEmail;

    @NotNull(message = "Amount offered is required")
    @Positive(message = "Amount offered must be a positive value")
    private Double amountOffered;

    @Size(max = 500, message = "Notes must not exceed 500 characters")
    private String notes;

    public InvestmentRequest() {}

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
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}