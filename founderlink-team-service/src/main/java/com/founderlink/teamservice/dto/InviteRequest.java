package com.founderlink.teamservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class InviteRequest {

    @NotBlank(message = "Startup name is required")
    private String startupName;

    @Email @NotBlank(message = "Member email is required")
    private String memberEmail;

    @NotBlank(message = "Role is required")
    private String role;

    public InviteRequest() {}

    public String getStartupName() { return startupName; }
    public void setStartupName(String startupName) { this.startupName = startupName; }
    public String getMemberEmail() { return memberEmail; }
    public void setMemberEmail(String memberEmail) { this.memberEmail = memberEmail; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}