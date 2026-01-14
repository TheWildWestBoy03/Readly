package com.example.shopping_cart_service.config;

import lombok.Data;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Data
public class RabbitMQConfig {
    @Value("${rabbitmq.queue.name}")
    private String queueName;

    @Value("${rabbitmq.borrow-queue.name}")
    private String borrowQueueName;

    @Value("${rabbitmq.expiration-queue.name}")
    private String expirationQueueName;

    @Value("${rabbitmq.topic-exchange-name.name}")
    private String exchangeName;

    @Value("${rabbitmq.routing-key.name}")
    private String routingKeyName;

    @Value("${rabbitmq.borrow-routing-key.name}")
    private String borrowRoutingKeyName;

    @Value("${rabbitmq.expiration-routing-key.name}")
    private String expirationRoutingKeyName;

    @Bean
    public Queue queue() {
        return new Queue(queueName, true);
    }

    @Bean
    public Queue borrowQueue() {
        return new Queue(borrowQueueName, true);
    }

    @Bean
    public Queue expirationQueue() {
        return new Queue(expirationQueueName, true);
    }

    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(exchangeName);
    }

    @Bean
    public Binding binding(Queue queue, TopicExchange exchange) {
        return BindingBuilder.bind(queue).to(exchange).with(routingKeyName);
    }

    @Bean
    public Binding borrowingBinding(Queue borrowQueue, TopicExchange exchange) {
        return BindingBuilder.bind(borrowQueue).to(exchange).with(borrowRoutingKeyName);
    }

    @Bean
    public Binding expiredBinding(Queue expirationQueue, TopicExchange exchange) {
        return BindingBuilder.bind(expirationQueue).to(exchange).with(expirationRoutingKeyName);
    }

    @Bean
    public MessageConverter convertPayment() {
        return new JacksonJsonMessageConverter();
    }
}
