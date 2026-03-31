package com.founderlink.investmentservice.service;

import com.founderlink.investmentservice.dto.InvestmentRequest;
import com.founderlink.investmentservice.dto.client.StartupResponse;
import com.founderlink.investmentservice.entity.Investment;
import com.founderlink.investmentservice.entity.InvestmentStatus;
import com.founderlink.investmentservice.event.InvestmentCreatedEvent;
import com.founderlink.investmentservice.feign.StartupServiceClient;
import com.founderlink.investmentservice.publisher.InvestmentEventPublisher;
import com.founderlink.investmentservice.repository.InvestmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InvestmentService {

    private static final Logger log = LoggerFactory.getLogger(InvestmentService.class);

    private final InvestmentRepository repository;
    private final StartupServiceClient startupServiceClient;
    private final InvestmentEventPublisher publisher;

    public InvestmentService(InvestmentRepository repository,
                              StartupServiceClient startupServiceClient,
                              InvestmentEventPublisher publisher) {
        this.repository = repository;
        this.startupServiceClient = startupServiceClient;
        this.publisher = publisher;
    }

    // Evict list caches on create
    @Caching(evict = {
        @CacheEvict(value = "investments",         allEntries = true),
        @CacheEvict(value = "investmentsByStatus", allEntries = true),
        @CacheEvict(value = "investmentsByInvestor", allEntries = true),
        @CacheEvict(value = "investmentsByFounder",  allEntries = true)
    })
    public Investment createInvestment(InvestmentRequest request) {
        log.info("Investment request: investor={}, startup={}, amount={}",
                request.getInvestorEmail(), request.getStartupName(), request.getAmountOffered());
        StartupResponse startup = startupServiceClient.getStartupByName(request.getStartupName());

        if (startup == null) {
            log.warn("Startup not found for investment: {}", request.getStartupName());
            throw new RuntimeException("Startup not found: " + request.getStartupName());
        }
        if (!startup.getFounderEmail().equalsIgnoreCase(request.getFounderEmail())) {
            throw new RuntimeException("Founder email does not match the startup owner");
        }

        Investment investment = new Investment();
        investment.setInvestorName(request.getInvestorName());
        investment.setInvestorEmail(request.getInvestorEmail());
        investment.setStartupName(request.getStartupName());
        investment.setFounderEmail(request.getFounderEmail());
        investment.setAmountOffered(request.getAmountOffered());
        investment.setStatus(InvestmentStatus.PENDING);
        investment.setNotes(request.getNotes());

        Investment saved = repository.save(investment);

        publisher.publishInvestmentCreatedEvent(new InvestmentCreatedEvent(
                saved.getId(), saved.getInvestorEmail(),
                saved.getFounderEmail(), saved.getStartupName(), saved.getAmountOffered()
        ));

        log.info("Investment created: id={}, status=PENDING", saved.getId());
        return saved;
    }

    // Status changes evict the status list and refresh the individual entry
    @Caching(
        put  = { @CachePut(value = "investmentById", key = "#id") },
        evict = {
            @CacheEvict(value = "investmentsByStatus", allEntries = true),
            @CacheEvict(value = "investments",         allEntries = true)
        }
    )
    public Investment approveInvestment(Long id) {
        Investment investment = getById(id);
        log.info("Investment approved: id={}", id);
        investment.setStatus(InvestmentStatus.APPROVED);
        return repository.save(investment);
    }

    @Caching(
        put  = { @CachePut(value = "investmentById", key = "#id") },
        evict = {
            @CacheEvict(value = "investmentsByStatus", allEntries = true),
            @CacheEvict(value = "investments",         allEntries = true)
        }
    )
    public Investment rejectInvestment(Long id) {
        Investment investment = getById(id);
        log.info("Investment rejected: id={}", id);
        investment.setStatus(InvestmentStatus.REJECTED);
        return repository.save(investment);
    }

    @Caching(
        put  = { @CachePut(value = "investmentById", key = "#id") },
        evict = {
            @CacheEvict(value = "investmentsByStatus", allEntries = true),
            @CacheEvict(value = "investments",         allEntries = true)
        }
    )
    public Investment completeInvestment(Long id) {
        Investment investment = getById(id);
        log.info("Investment completed: id={}", id);
        investment.setStatus(InvestmentStatus.COMPLETED);
        return repository.save(investment);
    }

    @Cacheable(value = "investments", key = "'all'")
    public List<Investment> getAllInvestments() { return repository.findAll(); }

    @Cacheable(value = "investmentById", key = "#id")
    public Investment getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Investment not found: " + id));
    }

    @Cacheable(value = "investmentsByInvestor", key = "#email")
    public List<Investment> getByInvestorEmail(String email) {
        return repository.findByInvestorEmail(email);
    }

    @Cacheable(value = "investmentsByFounder", key = "#email")
    public List<Investment> getByFounderEmail(String email) {
        return repository.findByFounderEmail(email);
    }

    public List<Investment> getByStartupName(String startupName) {
        return repository.findByStartupName(startupName);
    }

    @Cacheable(value = "investmentsByStatus", key = "#status.name()")
    public List<Investment> getByStatus(InvestmentStatus status) {
        return repository.findByStatus(status);
    }

    @Caching(evict = {
        @CacheEvict(value = "investmentById",       key = "#id"),
        @CacheEvict(value = "investments",          allEntries = true),
        @CacheEvict(value = "investmentsByStatus",  allEntries = true),
        @CacheEvict(value = "investmentsByInvestor",allEntries = true),
        @CacheEvict(value = "investmentsByFounder", allEntries = true)
    })
    public String deleteInvestment(Long id) {
        repository.delete(getById(id));
        return "Investment deleted successfully";
    }
}