package com.founderlink.teamservice.publisher;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import com.founderlink.teamservice.config.RabbitMQConfig;
import com.founderlink.teamservice.event.TeamMemberAddedEvent;

@Service
public class TeamEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public TeamEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishTeamMemberAddedEvent(TeamMemberAddedEvent event) {
        rabbitTemplate.convertAndSend(RabbitMQConfig.TEAM_QUEUE, event);
    }
}