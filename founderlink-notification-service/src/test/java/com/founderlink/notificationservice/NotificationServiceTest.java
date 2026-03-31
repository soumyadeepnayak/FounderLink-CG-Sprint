package com.founderlink.notificationservice;

import com.founderlink.notificationservice.dto.NotificationRequest;
import com.founderlink.notificationservice.entity.Notification;
import com.founderlink.notificationservice.repository.NotificationRepository;
import com.founderlink.notificationservice.service.NotificationService;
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
class NotificationServiceTest {

    @Mock private NotificationRepository repository;

    @InjectMocks
    private NotificationService service;

    private Notification mockNotification;
    private NotificationRequest mockRequest;

    @BeforeEach
    void setUp() {
        mockNotification = new Notification();
        mockNotification.setId(1L);
        mockNotification.setUserEmail("sumit.gupta@founderlink.com");
        mockNotification.setTitle("Startup Created");
        mockNotification.setMessage("Your startup EduVerse is live.");
        mockNotification.setType("STARTUP");
        mockNotification.setRead(false);
        mockNotification.setCreatedAt(LocalDateTime.now());

        mockRequest = new NotificationRequest();
        mockRequest.setUserEmail("sumit.gupta@founderlink.com");
        mockRequest.setTitle("Startup Created");
        mockRequest.setMessage("Your startup EduVerse is live.");
        mockRequest.setType("STARTUP");
    }

    @Test
    void createNotification_Success() {
        when(repository.save(any(Notification.class))).thenReturn(mockNotification);

        Notification result = service.createNotification(mockRequest);

        assertNotNull(result);
        assertEquals("sumit.gupta@founderlink.com", result.getUserEmail());
        assertEquals("Startup Created", result.getTitle());
        assertFalse(result.isRead());
        verify(repository).save(any(Notification.class));
    }

    @Test
    void getAllNotifications_ReturnsList() {
        when(repository.findAll()).thenReturn(List.of(mockNotification));

        List<Notification> result = service.getAllNotifications();

        assertEquals(1, result.size());
    }

    @Test
    void getById_Success() {
        when(repository.findById(1L)).thenReturn(Optional.of(mockNotification));

        Notification result = service.getById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void getById_ThrowsWhenNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.getById(99L));
    }

    @Test
    void getByUserEmail_ReturnsList() {
        when(repository.findByUserEmail("sumit.gupta@founderlink.com")).thenReturn(List.of(mockNotification));

        List<Notification> result = service.getByUserEmail("sumit.gupta@founderlink.com");

        assertEquals(1, result.size());
        assertEquals("sumit.gupta@founderlink.com", result.get(0).getUserEmail());
    }

    @Test
    void getUnreadByUserEmail_ReturnsList() {
        when(repository.findByUserEmailAndIsRead("sumit.gupta@founderlink.com", false))
                .thenReturn(List.of(mockNotification));

        List<Notification> result = service.getUnreadByUserEmail("sumit.gupta@founderlink.com");

        assertEquals(1, result.size());
        assertFalse(result.get(0).isRead());
    }

    @Test
    void getByType_ReturnsList() {
        when(repository.findByType("STARTUP")).thenReturn(List.of(mockNotification));

        List<Notification> result = service.getByType("STARTUP");

        assertEquals(1, result.size());
        assertEquals("STARTUP", result.get(0).getType());
    }

    @Test
    void markAsRead_SetsReadTrue() {
        when(repository.findById(1L)).thenReturn(Optional.of(mockNotification));
        when(repository.save(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));

        Notification result = service.markAsRead(1L);

        assertTrue(result.isRead());
        verify(repository).save(any(Notification.class));
    }

    @Test
    void markAsRead_ThrowsWhenNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.markAsRead(99L));
    }

    @Test
    void deleteNotification_Success() {
        when(repository.findById(1L)).thenReturn(Optional.of(mockNotification));
        doNothing().when(repository).delete(mockNotification);

        String result = service.deleteNotification(1L);

        assertEquals("Notification deleted successfully", result);
        verify(repository).delete(mockNotification);
    }

    @Test
    void deleteNotification_ThrowsWhenNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.deleteNotification(99L));
    }
}
