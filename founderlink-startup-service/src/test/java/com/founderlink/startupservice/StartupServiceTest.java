package com.founderlink.startupservice;

import com.founderlink.startupservice.dto.StartupRequest;
import com.founderlink.startupservice.entity.FundingStage;
import com.founderlink.startupservice.entity.Startup;
import com.founderlink.startupservice.publisher.StartupEventPublisher;
import com.founderlink.startupservice.repository.StartupRepository;
import com.founderlink.startupservice.service.StartupService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StartupServiceTest {

    @Mock private StartupRepository repository;
    @Mock private StartupEventPublisher publisher;

    @InjectMocks
    private StartupService service;

    private Startup mockStartup;
    private StartupRequest mockRequest;

    @BeforeEach
    void setUp() {
        mockStartup = new Startup();
        mockStartup.setId(1L);
        mockStartup.setStartupName("EduVerse");
        mockStartup.setIndustry("EdTech");
        mockStartup.setFundingStage(FundingStage.MVP);
        mockStartup.setFounderEmail("sumit.gupta@founderlink.com");
        mockStartup.setFundingGoal(5000000.0);
        mockStartup.setLocation("Bengaluru, India");

        mockRequest = new StartupRequest();
        mockRequest.setStartupName("EduVerse");
        mockRequest.setIndustry("EdTech");
        mockRequest.setFundingStage(FundingStage.MVP);
        mockRequest.setDescription("AI-powered personalized learning");
        mockRequest.setFounderEmail("sumit.gupta@founderlink.com");
        mockRequest.setFundingGoal(5000000.0);
        mockRequest.setLocation("Bengaluru, India");
    }

    @Test
    void createStartup_Success() {
        when(repository.save(any(Startup.class))).thenReturn(mockStartup);
        doNothing().when(publisher).publishStartupCreatedEvent(any());

        Startup result = service.createStartup(mockRequest);

        assertNotNull(result);
        assertEquals("EduVerse", result.getStartupName());
        assertEquals(FundingStage.MVP, result.getFundingStage());
        verify(repository).save(any(Startup.class));
        verify(publisher).publishStartupCreatedEvent(any());
    }

    @Test
    void getAllStartups_ReturnsList() {
        when(repository.findAll()).thenReturn(List.of(mockStartup));

        List<Startup> result = service.getAllStartups();

        assertEquals(1, result.size());
        assertEquals("EduVerse", result.get(0).getStartupName());
    }

    @Test
    void getStartupById_Success() {
        when(repository.findById(1L)).thenReturn(Optional.of(mockStartup));

        Startup result = service.getStartupById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void getStartupById_ThrowsWhenNotFound() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.getStartupById(999L));
    }

    @Test
    void getByFounderEmail_ReturnsList() {
        when(repository.findByFounderEmail("sumit.gupta@founderlink.com")).thenReturn(List.of(mockStartup));

        List<Startup> result = service.getByFounderEmail("sumit.gupta@founderlink.com");

        assertEquals(1, result.size());
    }

    @Test
    void getByIndustry_ReturnsList() {
        when(repository.findByIndustry("EdTech")).thenReturn(List.of(mockStartup));

        List<Startup> result = service.getByIndustry("EdTech");

        assertEquals(1, result.size());
        assertEquals("EdTech", result.get(0).getIndustry());
    }

    @Test
    void getByFundingStage_ReturnsList() {
        when(repository.findByFundingStage(FundingStage.MVP)).thenReturn(List.of(mockStartup));

        List<Startup> result = service.getByFundingStage(FundingStage.MVP);

        assertEquals(1, result.size());
        assertEquals(FundingStage.MVP, result.get(0).getFundingStage());
    }

    @Test
    void getByStartupNameExact_Success() {
        when(repository.findByStartupName("EduVerse")).thenReturn(Optional.of(mockStartup));

        Startup result = service.getByStartupNameExact("EduVerse");

        assertNotNull(result);
        assertEquals("EduVerse", result.getStartupName());
    }

    @Test
    void getByStartupNameExact_ThrowsWhenNotFound() {
        when(repository.findByStartupName("GhostStartup")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.getByStartupNameExact("GhostStartup"));
    }

    @Test
    void updateStartup_Success() {
        mockRequest.setFundingStage(FundingStage.EARLY_TRACTION);
        mockRequest.setFundingGoal(15000000.0);

        when(repository.findById(1L)).thenReturn(Optional.of(mockStartup));
        when(repository.save(any(Startup.class))).thenAnswer(inv -> inv.getArgument(0));

        Startup result = service.updateStartup(1L, mockRequest);

        assertNotNull(result);
        assertEquals(FundingStage.EARLY_TRACTION, result.getFundingStage());
        assertEquals(15000000.0, result.getFundingGoal());
    }

    @Test
    void deleteStartup_Success() {
        when(repository.findById(1L)).thenReturn(Optional.of(mockStartup));
        doNothing().when(repository).delete(mockStartup);

        String result = service.deleteStartup(1L);

        assertEquals("Startup deleted successfully", result);
        verify(repository).delete(mockStartup);
    }
}
