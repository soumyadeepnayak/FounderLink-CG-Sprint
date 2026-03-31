package com.founderlink.investmentservice;

import com.founderlink.investmentservice.dto.InvestmentRequest;
import com.founderlink.investmentservice.dto.client.StartupResponse;
import com.founderlink.investmentservice.entity.Investment;
import com.founderlink.investmentservice.entity.InvestmentStatus;
import com.founderlink.investmentservice.feign.StartupServiceClient;
import com.founderlink.investmentservice.publisher.InvestmentEventPublisher;
import com.founderlink.investmentservice.repository.InvestmentRepository;
import com.founderlink.investmentservice.service.InvestmentService;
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
class InvestmentServiceTest {

    @Mock private InvestmentRepository repository;
    @Mock private StartupServiceClient startupServiceClient;
    @Mock private InvestmentEventPublisher publisher;

    @InjectMocks
    private InvestmentService service;

    private Investment mockInvestment;
    private InvestmentRequest mockRequest;
    private StartupResponse mockStartup;

    @BeforeEach
    void setUp() {
        mockInvestment = new Investment();
        mockInvestment.setId(1L);
        mockInvestment.setInvestorName("Rahul Mehta");
        mockInvestment.setInvestorEmail("rahul.mehta@founderlink.com");
        mockInvestment.setStartupName("EduVerse");
        mockInvestment.setFounderEmail("sumit.gupta@founderlink.com");
        mockInvestment.setAmountOffered(1500000.0);
        mockInvestment.setStatus(InvestmentStatus.PENDING);

        mockRequest = new InvestmentRequest();
        mockRequest.setInvestorName("Rahul Mehta");
        mockRequest.setInvestorEmail("rahul.mehta@founderlink.com");
        mockRequest.setStartupName("EduVerse");
        mockRequest.setFounderEmail("sumit.gupta@founderlink.com");
        mockRequest.setAmountOffered(1500000.0);
        mockRequest.setNotes("8% equity");

        mockStartup = new StartupResponse();
        mockStartup.setStartupName("EduVerse");
        mockStartup.setFounderEmail("sumit.gupta@founderlink.com");
    }

    @Test
    void createInvestment_Success() {
        when(startupServiceClient.getStartupByName("EduVerse")).thenReturn(mockStartup);
        when(repository.save(any(Investment.class))).thenReturn(mockInvestment);
        doNothing().when(publisher).publishInvestmentCreatedEvent(any());

        Investment result = service.createInvestment(mockRequest);

        assertNotNull(result);
        assertEquals(InvestmentStatus.PENDING, result.getStatus());
        assertEquals("Rahul Mehta", result.getInvestorName());
        verify(repository).save(any(Investment.class));
        verify(publisher).publishInvestmentCreatedEvent(any());
    }

    @Test
    void createInvestment_ThrowsWhenStartupNotFound() {
        when(startupServiceClient.getStartupByName("GhostStartup")).thenReturn(null);
        mockRequest.setStartupName("GhostStartup");

        assertThrows(RuntimeException.class, () -> service.createInvestment(mockRequest));
    }

    @Test
    void createInvestment_ThrowsWhenFounderEmailMismatch() {
        mockStartup.setFounderEmail("another.founder@founderlink.com");
        when(startupServiceClient.getStartupByName("EduVerse")).thenReturn(mockStartup);

        assertThrows(RuntimeException.class, () -> service.createInvestment(mockRequest));
    }

    @Test
    void getAllInvestments_ReturnsList() {
        when(repository.findAll()).thenReturn(List.of(mockInvestment));

        List<Investment> result = service.getAllInvestments();

        assertEquals(1, result.size());
    }

    @Test
    void getById_Success() {
        when(repository.findById(1L)).thenReturn(Optional.of(mockInvestment));

        Investment result = service.getById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void getById_ThrowsWhenNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.getById(99L));
    }

    @Test
    void approveInvestment_ChangesStatusToApproved() {
        when(repository.findById(1L)).thenReturn(Optional.of(mockInvestment));
        when(repository.save(any(Investment.class))).thenAnswer(inv -> inv.getArgument(0));

        Investment result = service.approveInvestment(1L);

        assertEquals(InvestmentStatus.APPROVED, result.getStatus());
    }

    @Test
    void rejectInvestment_ChangesStatusToRejected() {
        when(repository.findById(1L)).thenReturn(Optional.of(mockInvestment));
        when(repository.save(any(Investment.class))).thenAnswer(inv -> inv.getArgument(0));

        Investment result = service.rejectInvestment(1L);

        assertEquals(InvestmentStatus.REJECTED, result.getStatus());
    }

    @Test
    void completeInvestment_ChangesStatusToCompleted() {
        when(repository.findById(1L)).thenReturn(Optional.of(mockInvestment));
        when(repository.save(any(Investment.class))).thenAnswer(inv -> inv.getArgument(0));

        Investment result = service.completeInvestment(1L);

        assertEquals(InvestmentStatus.COMPLETED, result.getStatus());
    }

    @Test
    void getByStatus_ReturnsList() {
        when(repository.findByStatus(InvestmentStatus.PENDING)).thenReturn(List.of(mockInvestment));

        List<Investment> result = service.getByStatus(InvestmentStatus.PENDING);

        assertEquals(1, result.size());
        assertEquals(InvestmentStatus.PENDING, result.get(0).getStatus());
    }

    @Test
    void getByInvestorEmail_ReturnsList() {
        when(repository.findByInvestorEmail("rahul.mehta@founderlink.com")).thenReturn(List.of(mockInvestment));

        List<Investment> result = service.getByInvestorEmail("rahul.mehta@founderlink.com");

        assertEquals(1, result.size());
    }

    @Test
    void deleteInvestment_Success() {
        when(repository.findById(1L)).thenReturn(Optional.of(mockInvestment));
        doNothing().when(repository).delete(mockInvestment);

        String result = service.deleteInvestment(1L);

        assertEquals("Investment deleted successfully", result);
        verify(repository).delete(mockInvestment);
    }
}
