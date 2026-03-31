package com.founderlink.notificationservice.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String STARTUP_QUEUE = "startup.queue";
    public static final String INVESTMENT_QUEUE = "investment.queue";
    public static final String TEAM_QUEUE = "team.queue";

    @Bean
    public Queue startupQueue() {
        return new Queue(STARTUP_QUEUE, true);
    }

    @Bean
    public Queue investmentQueue() {
        return new Queue(INVESTMENT_QUEUE, true);
    }

    @Bean
    public Queue teamQueue() {
        return new Queue(TEAM_QUEUE, true);
    }

    @Bean
    public Jackson2JsonMessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}