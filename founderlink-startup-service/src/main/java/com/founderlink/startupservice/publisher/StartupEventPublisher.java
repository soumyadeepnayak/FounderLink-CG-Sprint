package com.founderlink.startupservice.publisher;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import com.founderlink.startupservice.config.RabbitMQConfig;
import com.founderlink.startupservice.event.StartupCreatedEvent;

@Service
public class StartupEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public StartupEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishStartupCreatedEvent(StartupCreatedEvent event) {
        rabbitTemplate.convertAndSend(RabbitMQConfig.STARTUP_QUEUE, event);
    }
}