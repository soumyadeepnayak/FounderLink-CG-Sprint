package com.founderlink.messagingservice;

import com.founderlink.messagingservice.dto.MessageRequest;
import com.founderlink.messagingservice.entity.Message;
import com.founderlink.messagingservice.repository.MessageRepository;
import com.founderlink.messagingservice.service.MessageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MessageServiceTest {

    @Mock private MessageRepository repository;

    @InjectMocks
    private MessageService service;

    private Message mockMessage;
    private MessageRequest mockRequest;

    @BeforeEach
    void setUp() {
        mockMessage = new Message();
        mockMessage.setId(1L);
        mockMessage.setSenderEmail("rahul.mehta@founderlink.com");
        mockMessage.setReceiverEmail("sumit.gupta@founderlink.com");
        mockMessage.setSubject("Investment Term Sheet Discussion");
        mockMessage.setContent("Hi Sumit! Excited about EduVerse.");
        mockMessage.setSentAt(LocalDateTime.now());

        mockRequest = new MessageRequest();
        mockRequest.setSenderEmail("rahul.mehta@founderlink.com");
        mockRequest.setReceiverEmail("sumit.gupta@founderlink.com");
        mockRequest.setSubject("Investment Term Sheet Discussion");
        mockRequest.setContent("Hi Sumit! Excited about EduVerse.");
    }

    @Test
    void sendMessage_Success() {
        when(repository.save(any(Message.class))).thenReturn(mockMessage);

        Message result = service.sendMessage(mockRequest);

        assertNotNull(result);
        assertEquals("rahul.mehta@founderlink.com", result.getSenderEmail());
        assertEquals("sumit.gupta@founderlink.com", result.getReceiverEmail());
        assertEquals("Investment Term Sheet Discussion", result.getSubject());
        verify(repository).save(any(Message.class));
    }

    @Test
    void getAllMessages_ReturnsList() {
        when(repository.findAll()).thenReturn(List.of(mockMessage));

        List<Message> result = service.getAllMessages();

        assertEquals(1, result.size());
    }

    @Test
    void getById_Success() {
        when(repository.findById(1L)).thenReturn(Optional.of(mockMessage));

        Message result = service.getById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void getById_ThrowsWhenNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.getById(99L));
    }

    @Test
    void getBySender_ReturnsList() {
        when(repository.findBySenderEmail("rahul.mehta@founderlink.com")).thenReturn(List.of(mockMessage));

        List<Message> result = service.getBySender("rahul.mehta@founderlink.com");

        assertEquals(1, result.size());
        assertEquals("rahul.mehta@founderlink.com", result.get(0).getSenderEmail());
    }

    @Test
    void getByReceiver_ReturnsList() {
        when(repository.findByReceiverEmail("sumit.gupta@founderlink.com")).thenReturn(List.of(mockMessage));

        List<Message> result = service.getByReceiver("sumit.gupta@founderlink.com");

        assertEquals(1, result.size());
        assertEquals("sumit.gupta@founderlink.com", result.get(0).getReceiverEmail());
    }

    @Test
    void getConversation_ReturnsList() {
        when(repository.findBySenderEmailAndReceiverEmail(
                "rahul.mehta@founderlink.com", "sumit.gupta@founderlink.com"))
                .thenReturn(List.of(mockMessage));

        List<Message> result = service.getConversation(
                "rahul.mehta@founderlink.com", "sumit.gupta@founderlink.com");

        assertEquals(1, result.size());
    }

    @Test
    void deleteMessage_Success() {
        when(repository.findById(1L)).thenReturn(Optional.of(mockMessage));
        doNothing().when(repository).delete(mockMessage);

        String result = service.deleteMessage(1L);

        assertEquals("Message deleted successfully", result);
        verify(repository).delete(mockMessage);
    }

    @Test
    void deleteMessage_ThrowsWhenNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.deleteMessage(99L));
    }
}
