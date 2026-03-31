package com.founderlink.notificationservice.service;

import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import com.founderlink.notificationservice.dto.NotificationRequest;
import com.founderlink.notificationservice.entity.Notification;
import com.founderlink.notificationservice.repository.NotificationRepository;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository repository;

    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }

    // New notification: evict user's notification list caches
    @Caching(evict = {
        @CacheEvict(value = "notificationsByUser", key = "#request.userEmail"),
        @CacheEvict(value = "unreadByUser",        key = "#request.userEmail")
    })
    public Notification createNotification(NotificationRequest request) {
        log.info("Creating notification: user={}, type={}", request.getUserEmail(), request.getType());
        Notification notification = new Notification();
        notification.setUserEmail(request.getUserEmail());
        notification.setTitle(request.getTitle());
        notification.setMessage(request.getMessage());
        notification.setType(request.getType());
        notification.setRead(false);
        notification.setCreatedAt(LocalDateTime.now());

        return repository.save(notification);
    }

    // Not cached — admin-only, infrequently used
    public List<Notification> getAllNotifications() {
        return repository.findAll();
    }

    @Cacheable(value = "notificationById", key = "#id")
    public Notification getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found with id: " + id));
    }

    @Cacheable(value = "notificationsByUser", key = "#userEmail")
    public List<Notification> getByUserEmail(String userEmail) {
        return repository.findByUserEmail(userEmail);
    }

    @Cacheable(value = "unreadByUser", key = "#userEmail")
    public List<Notification> getUnreadByUserEmail(String userEmail) {
        return repository.findByUserEmailAndIsRead(userEmail, false);
    }

    public List<Notification> getByType(String type) {
        return repository.findByType(type);
    }

    // markAsRead: refresh ID cache and evict user list caches (unread count changes)
    @Caching(
        put  = { @CachePut(value = "notificationById", key = "#id") },
        evict = {
            @CacheEvict(value = "notificationsByUser", allEntries = true),
            @CacheEvict(value = "unreadByUser",        allEntries = true)
        }
    )
    public Notification markAsRead(Long id) {
        Notification notification = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found with id: " + id));

        notification.setRead(true);
        Notification updated = repository.save(notification);
        log.info("Notification marked as read: id={}", id);
        return updated;
    }

    @Caching(evict = {
        @CacheEvict(value = "notificationById",    key = "#id"),
        @CacheEvict(value = "notificationsByUser", allEntries = true),
        @CacheEvict(value = "unreadByUser",        allEntries = true)
    })
    public String deleteNotification(Long id) {
        Notification notification = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found with id: " + id));

        repository.delete(notification);
        log.info("Notification deleted: id={}", id);
        return "Notification deleted successfully";
    }
}