package com.founderlink.notificationservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.founderlink.notificationservice.entity.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserEmail(String userEmail);
    List<Notification> findByUserEmailAndIsRead(String userEmail, boolean isRead);
    List<Notification> findByType(String type);
}