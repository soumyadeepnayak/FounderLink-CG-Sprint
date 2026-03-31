package com.founderlink.messagingservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class MessageRequest {

    @Email(message = "Invalid sender email")
    @NotBlank(message = "Sender email is required")
    private String senderEmail;

    @Email(message = "Invalid receiver email")
    @NotBlank(message = "Receiver email is required")
    private String receiverEmail;

    @NotBlank(message = "Subject is required")
    @Size(min = 2, max = 200, message = "Subject must be between 2 and 200 characters")
    private String subject;

    @NotBlank(message = "Content is required")
    @Size(min = 1, max = 2000, message = "Message content must not exceed 2000 characters")
    private String content;

    public MessageRequest() {
    }

    public String getSenderEmail() {
        return senderEmail;
    }

    public void setSenderEmail(String senderEmail) {
        this.senderEmail = senderEmail;
    }

    public String getReceiverEmail() {
        return receiverEmail;
    }

    public void setReceiverEmail(String receiverEmail) {
        this.receiverEmail = receiverEmail;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}