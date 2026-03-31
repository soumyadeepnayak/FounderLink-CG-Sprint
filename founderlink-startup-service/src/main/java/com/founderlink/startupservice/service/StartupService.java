package com.founderlink.startupservice.service;

import com.founderlink.startupservice.dto.StartupRequest;
import com.founderlink.startupservice.entity.FundingStage;
import com.founderlink.startupservice.entity.Startup;
import com.founderlink.startupservice.event.StartupCreatedEvent;
import com.founderlink.startupservice.publisher.StartupEventPublisher;
import com.founderlink.startupservice.repository.StartupRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StartupService {

    private static final Logger log = LoggerFactory.getLogger(StartupService.class);

    private final StartupRepository repository;
    private final StartupEventPublisher publisher;

    public StartupService(StartupRepository repository, StartupEventPublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    // Evict all list caches on create so next fetch is fresh from DB
    @Caching(evict = {
        @CacheEvict(value = "startups",           allEntries = true),
        @CacheEvict(value = "startupsByFounder",  allEntries = true),
        @CacheEvict(value = "startupsByIndustry", allEntries = true),
        @CacheEvict(value = "startupsByStage",    allEntries = true)
    })
    public Startup createStartup(StartupRequest request) {
        log.info("Creating startup: name={}, founder={}", request.getStartupName(), request.getFounderEmail());
        Startup startup = new Startup();
        startup.setStartupName(request.getStartupName());
        startup.setIndustry(request.getIndustry());
        startup.setFundingStage(request.getFundingStage());
        startup.setDescription(request.getDescription());
        startup.setFounderEmail(request.getFounderEmail());
        startup.setFundingGoal(request.getFundingGoal());
        startup.setLocation(request.getLocation());

        Startup saved = repository.save(startup);

        publisher.publishStartupCreatedEvent(new StartupCreatedEvent(
                saved.getId(), saved.getFounderEmail(),
                saved.getIndustry(), saved.getFundingGoal()
        ));

        log.info("Startup created: id={}, name={}", saved.getId(), saved.getStartupName());
        return saved;
    }

    @Cacheable(value = "startups", key = "'all'")
    public List<Startup> getAllStartups() { return repository.findAll(); }

    @Cacheable(value = "startupById", key = "#id")
    public Startup getStartupById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Startup not found: " + id));
    }

    @Cacheable(value = "startupsByFounder", key = "#email")
    public List<Startup> getByFounderEmail(String email) {
        return repository.findByFounderEmail(email);
    }

    @Cacheable(value = "startupsByIndustry", key = "#industry")
    public List<Startup> getByIndustry(String industry) {
        return repository.findByIndustry(industry);
    }

    @Cacheable(value = "startupsByStage", key = "#stage.name()")
    public List<Startup> getByFundingStage(FundingStage stage) {
        return repository.findByFundingStage(stage);
    }

    @Cacheable(value = "startupByName", key = "#startupName")
    public Startup getByStartupNameExact(String startupName) {
        return repository.findByStartupName(startupName)
                .orElseThrow(() -> new RuntimeException("Startup not found: " + startupName));
    }

    // Update: refresh the specific entries and evict list caches
    @Caching(
        put  = { @CachePut(value = "startupById", key = "#id") },
        evict = {
            @CacheEvict(value = "startups",           allEntries = true),
            @CacheEvict(value = "startupByName",      allEntries = true),
            @CacheEvict(value = "startupsByFounder",  allEntries = true),
            @CacheEvict(value = "startupsByIndustry", allEntries = true),
            @CacheEvict(value = "startupsByStage",    allEntries = true)
        }
    )
    public Startup updateStartup(Long id, StartupRequest request) {
        log.info("Updating startup id={}", id);
        Startup startup = getStartupById(id);
        startup.setStartupName(request.getStartupName());
        startup.setIndustry(request.getIndustry());
        startup.setFundingStage(request.getFundingStage());
        startup.setDescription(request.getDescription());
        startup.setFounderEmail(request.getFounderEmail());
        startup.setFundingGoal(request.getFundingGoal());
        startup.setLocation(request.getLocation());
        return repository.save(startup);
    }

    @Caching(evict = {
        @CacheEvict(value = "startupById",        key = "#id"),
        @CacheEvict(value = "startups",           allEntries = true),
        @CacheEvict(value = "startupByName",      allEntries = true),
        @CacheEvict(value = "startupsByFounder",  allEntries = true),
        @CacheEvict(value = "startupsByIndustry", allEntries = true),
        @CacheEvict(value = "startupsByStage",    allEntries = true)
    })
    public String deleteStartup(Long id) {
        log.info("Deleting startup id={}", id);
        repository.delete(getStartupById(id));
        return "Startup deleted successfully";
    }
}