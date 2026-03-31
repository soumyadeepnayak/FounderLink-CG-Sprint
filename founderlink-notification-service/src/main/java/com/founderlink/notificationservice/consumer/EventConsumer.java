package com.founderlink.notificationservice.consumer;

import com.founderlink.notificationservice.config.RabbitMQConfig;
import com.founderlink.notificationservice.entity.Notification;
import com.founderlink.notificationservice.event.InvestmentCreatedEvent;
import com.founderlink.notificationservice.event.StartupCreatedEvent;
import com.founderlink.notificationservice.event.TeamMemberAddedEvent;
import com.founderlink.notificationservice.repository.NotificationRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class EventConsumer {

    private final NotificationRepository repository;

    public EventConsumer(NotificationRepository repository) { this.repository = repository; }

    @RabbitListener(queues = RabbitMQConfig.STARTUP_QUEUE)
    public void handleStartupCreated(StartupCreatedEvent event) {
        save(event.getFounderEmail(),
                "Startup Created",
                "Your startup (ID: " + event.getStartupId() + ") in industry '"
                        + event.getIndustry() + "' with funding goal $" + event.getFundingGoal() + " is live.",
                "STARTUP");
    }

    @RabbitListener(queues = RabbitMQConfig.INVESTMENT_QUEUE)
    public void handleInvestmentCreated(InvestmentCreatedEvent event) {
        save(event.getFounderEmail(),
                "New Investment Offer",
                "Investment of $" + event.getAmountOffered() + " received for startup '"
                        + event.getStartupName() + "' from investor " + event.getInvestorEmail(),
                "INVESTMENT");
    }

    @RabbitListener(queues = RabbitMQConfig.TEAM_QUEUE)
    public void handleTeamMemberAdded(TeamMemberAddedEvent event) {
        save(event.getMemberEmail(),
                "Team Invitation Accepted",
                "You have joined startup '" + event.getStartupName() + "' as " + event.getRole(),
                "TEAM");
    }

    private void save(String userEmail, String title, String message, String type) {
        Notification n = new Notification();
        n.setUserEmail(userEmail);
        n.setTitle(title);
        n.setMessage(message);
        n.setType(type);
        n.setRead(false);
        n.setCreatedAt(LocalDateTime.now());
        repository.save(n);
    }
}