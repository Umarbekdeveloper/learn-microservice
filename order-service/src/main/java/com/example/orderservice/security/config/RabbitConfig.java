package com.example.orderservice.security.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "order.exchange";

    public static final String CHECK_QUEUE = "inventory.check.queue";

    public static final String RESULT_QUEUE = "inventory.result.queue";

    public static final String CHECK_ROUTING_KEY = "inventory.check";

    public static final String RESULT_ROUTING_KEY = "inventory.result";

    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Queue checkQueue() {
        return new Queue(CHECK_QUEUE);
    }

    @Bean
    public Queue resultQueue() {
        return new Queue(RESULT_QUEUE);
    }

    @Bean
    public Binding checkBinding() {
        return BindingBuilder
                .bind(checkQueue())
                .to(exchange())
                .with(CHECK_ROUTING_KEY);
    }

    @Bean
    public Binding resultBinding() {
        return BindingBuilder
                .bind(resultQueue())
                .to(exchange())
                .with(RESULT_ROUTING_KEY);
    }
}