package com.example.orderservice.security.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.amqp.core.Queue;

@Configuration
public class RabbitConfig {

    // Bu o'zgaruvchilar OrderService ichida ishlatiladi
    public static final String EXCHANGE = "order.exchange";
    public static final String CHECK_ROUTING_KEY = "inventory.check";

    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EXCHANGE);
    }

    // Java ob'ektlarini (DTO) RabbitMQ ga JSON qilib yuborish uchun shart!
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    // RabbitConfig.java ichiga mana bu Beanni qo'shib qo'ying:
    @Bean
    public Queue orderCreatedQueue() {
        return new Queue("order.created.queue", true, false, false);
    }

    @Bean
    public Queue paymentSuccessQueue() {
        return new Queue("payment.success.queue", true);
    }
}