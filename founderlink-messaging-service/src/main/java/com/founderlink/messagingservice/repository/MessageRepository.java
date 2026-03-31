package com.founderlink.messagingservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.founderlink.messagingservice.entity.Message;

public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findBySenderEmail(String senderEmail);
    List<Message> findByReceiverEmail(String receiverEmail);
    List<Message> findBySenderEmailAndReceiverEmail(String senderEmail, String receiverEmail);
}