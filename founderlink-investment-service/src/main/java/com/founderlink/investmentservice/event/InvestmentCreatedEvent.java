package com.founderlink.investmentservice.event; 

import java.io.Serializable;

public class InvestmentCreatedEvent implements Serializable {

    private Long investmentId;
    private String investorEmail;
    private String founderEmail;
    private String startupName;
    private Double amountOffered;

    public InvestmentCreatedEvent() {}

    public InvestmentCreatedEvent(Long investmentId, String investorEmail,
                                   String founderEmail, String startupName, Double amountOffered) {
        this.investmentId = investmentId;
        this.investorEmail = investorEmail;
        this.founderEmail = founderEmail;
        this.startupName = startupName;
        this.amountOffered = amountOffered;
    }

    public Long getInvestmentId() { return investmentId; }
    public void setInvestmentId(Long investmentId) { this.investmentId = investmentId; }
    public String getInvestorEmail() { return investorEmail; }
    public void setInvestorEmail(String investorEmail) { this.investorEmail = investorEmail; }
    public String getFounderEmail() { return founderEmail; }
    public void setFounderEmail(String founderEmail) { this.founderEmail = founderEmail; }
    public String getStartupName() { return startupName; }
    public void setStartupName(String startupName) { this.startupName = startupName; }
    public Double getAmountOffered() { return amountOffered; }
    public void setAmountOffered(Double amountOffered) { this.amountOffered = amountOffered; }
}