package com.founderlink.notificationservice.event;

import java.io.Serializable;

public class TeamMemberAddedEvent implements Serializable {

    private String startupName;
    private String memberName;
    private String memberEmail;
    private String role;

    public TeamMemberAddedEvent() {}

    public TeamMemberAddedEvent(String startupName, String memberName,
                                 String memberEmail, String role) {
        this.startupName = startupName;
        this.memberName = memberName;
        this.memberEmail = memberEmail;
        this.role = role;
    }

    public String getStartupName() { return startupName; }
    public void setStartupName(String startupName) { this.startupName = startupName; }
    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }
    public String getMemberEmail() { return memberEmail; }
    public void setMemberEmail(String memberEmail) { this.memberEmail = memberEmail; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}