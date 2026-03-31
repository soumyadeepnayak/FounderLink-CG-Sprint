package com.founderlink.messagingservice.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.founderlink.messagingservice.dto.MessageRequest;
import com.founderlink.messagingservice.entity.Message;
import com.founderlink.messagingservice.service.MessageService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService service;

    public MessageController(MessageService service) { this.service = service; }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_FOUNDER') or hasAuthority('ROLE_INVESTOR') or hasAuthority('ROLE_COFUNDER')")
    public ResponseEntity<Message> sendMessage(@Valid @RequestBody MessageRequest request) {
        return new ResponseEntity<>(service.sendMessage(request), HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Message>> getAllMessages() {
        return ResponseEntity.ok(service.getAllMessages());
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Message> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping("/sender/{senderEmail}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Message>> getBySender(@PathVariable String senderEmail) {
        return ResponseEntity.ok(service.getBySender(senderEmail));
    }

    @GetMapping("/receiver/{receiverEmail}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Message>> getByReceiver(@PathVariable String receiverEmail) {
        return ResponseEntity.ok(service.getByReceiver(receiverEmail));
    }

    @GetMapping("/conversation")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Message>> getConversation(@RequestParam String senderEmail,
                                                         @RequestParam String receiverEmail) {
        return ResponseEntity.ok(service.getConversation(senderEmail, receiverEmail));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<String> deleteMessage(@PathVariable Long id) {
        return ResponseEntity.ok(service.deleteMessage(id));
    }
}