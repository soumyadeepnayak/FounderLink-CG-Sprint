package com.founderlink.investmentservice.publisher;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import com.founderlink.investmentservice.config.RabbitMQConfig;
import com.founderlink.investmentservice.event.InvestmentCreatedEvent;

@Service
public class InvestmentEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public InvestmentEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishInvestmentCreatedEvent(InvestmentCreatedEvent event) {
        rabbitTemplate.convertAndSend(RabbitMQConfig.INVESTMENT_QUEUE, event);
    }
}