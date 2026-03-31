package com.founderlink.messagingservice.service;

import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import com.founderlink.messagingservice.dto.MessageRequest;
import com.founderlink.messagingservice.entity.Message;
import com.founderlink.messagingservice.repository.MessageRepository;

@Service
public class MessageService {

    private static final Logger log = LoggerFactory.getLogger(MessageService.class);

    private final MessageRepository repository;

    public MessageService(MessageRepository repository) {
        this.repository = repository;
    }

    // New message: evict sender & receiver inbox caches and conversation thread
    @Caching(evict = {
        @CacheEvict(value = "messagesBySender",   key = "#request.senderEmail"),
        @CacheEvict(value = "messagesByReceiver", key = "#request.receiverEmail"),
        @CacheEvict(value = "conversation",       allEntries = true)
    })
    public Message sendMessage(MessageRequest request) {
        log.info("Message sent: from={} to={} subject='{}'",
                request.getSenderEmail(), request.getReceiverEmail(), request.getSubject());
        Message message = new Message();
        message.setSenderEmail(request.getSenderEmail());
        message.setReceiverEmail(request.getReceiverEmail());
        message.setSubject(request.getSubject());
        message.setContent(request.getContent());
        message.setSentAt(LocalDateTime.now());

        Message saved = repository.save(message);
        log.info("Message persisted: id={}", saved.getId());
        return saved;
    }

    // Not cached — admin-only, large dataset
    public List<Message> getAllMessages() {
        return repository.findAll();
    }

    @Cacheable(value = "messageById", key = "#id")
    public Message getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Message not found with id: " + id));
    }

    @Cacheable(value = "messagesBySender", key = "#senderEmail")
    public List<Message> getBySender(String senderEmail) {
        return repository.findBySenderEmail(senderEmail);
    }

    @Cacheable(value = "messagesByReceiver", key = "#receiverEmail")
    public List<Message> getByReceiver(String receiverEmail) {
        return repository.findByReceiverEmail(receiverEmail);
    }

    // Composite key: sender#receiver
    @Cacheable(value = "conversation", key = "#senderEmail + '#' + #receiverEmail")
    public List<Message> getConversation(String senderEmail, String receiverEmail) {
        return repository.findBySenderEmailAndReceiverEmail(senderEmail, receiverEmail);
    }

    @Caching(evict = {
        @CacheEvict(value = "messageById",        allEntries = true),
        @CacheEvict(value = "messagesBySender",   allEntries = true),
        @CacheEvict(value = "messagesByReceiver", allEntries = true),
        @CacheEvict(value = "conversation",       allEntries = true)
    })
    public String deleteMessage(Long id) {
        Message message = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Message not found with id: " + id));

        repository.delete(message);
        log.info("Message deleted: id={}", id);
        return "Message deleted successfully";
    }
}