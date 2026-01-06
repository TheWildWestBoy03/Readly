package com.example.shopping_cart_service.services;

import com.example.shopping_cart_service.dao.Book;
import com.example.shopping_cart_service.dao.PaymentConfirmation;
import com.example.shopping_cart_service.dao.ShoppingCart;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class NotificationHandlingService {
    private RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.topic-exchange-name.name}")
    private String exchangeName;

    @Value("${rabbitmq.routing-key.name}")
    private String routingKeyName;

    public NotificationHandlingService(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public String sendNotification(ShoppingCart shoppingCart, JwtAuthenticationToken jwtAuthenticationToken) {
        List<Book> books = shoppingCart.getBooks();
        PaymentConfirmation paymentConfirmation = new PaymentConfirmation(
                jwtAuthenticationToken.getToken().getClaimAsString("email"),
                jwtAuthenticationToken.getToken().getClaimAsString("name"),
                books
        );

        rabbitTemplate.convertAndSend(exchangeName, routingKeyName, paymentConfirmation);
        return "Payment confirmation: " + paymentConfirmation;
    }
}
