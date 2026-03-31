package com.founderlink.teamservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class TeamMemberRequest {

    @NotBlank(message = "Startup name is required")
    private String startupName;

    @NotBlank(message = "Member name is required")
    private String memberName;

    @Email(message = "Invalid member email")
    @NotBlank(message = "Member email is required")
    private String memberEmail;

    @NotBlank(message = "Role is required")
    private String role;

    private String experience;
    private String skills;

    public TeamMemberRequest() {
    }

    public String getStartupName() {
        return startupName;
    }

    public void setStartupName(String startupName) {
        this.startupName = startupName;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }

    public String getMemberEmail() {
        return memberEmail;
    }

    public void setMemberEmail(String memberEmail) {
        this.memberEmail = memberEmail;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getExperience() {
        return experience;
    }

    public void setExperience(String experience) {
        this.experience = experience;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }
}