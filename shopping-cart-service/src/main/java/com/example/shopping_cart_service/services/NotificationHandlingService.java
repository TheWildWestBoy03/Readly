package com.example.shopping_cart_service.services;

import com.example.shopping_cart_service.dao.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@Slf4j
public class NotificationHandlingService {
    private RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.topic-exchange-name.name}")
    private String exchangeName;

    @Value("${rabbitmq.routing-key.name}")
    private String routingKeyName;

    @Value("${rabbitmq.borrow-routing-key.name}")
    private String borrowRoutingKeyName;

    @Value("${rabbitmq.expiration-routing-key.name}")
    private String expirationRoutingKeyName;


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

    public String sendNotification(BorrowingCart borrowingCart, JwtAuthenticationToken jwtAuthenticationToken) {
        List<Book> books = borrowingCart.getBooks();
        BorrowingConfirmation borrowingConfirmation = new BorrowingConfirmation(
                jwtAuthenticationToken.getToken().getClaimAsString("email"),
                jwtAuthenticationToken.getToken().getClaimAsString("name"),
                books,
                LocalDate.now()
        );

        rabbitTemplate.convertAndSend(exchangeName, borrowRoutingKeyName, borrowingConfirmation);
        return "Payment confirmation: " + borrowingConfirmation;
    }

    public String sendNotification(BorrowedBooksSet borrowedBooksSet) {
        List<Book> books = borrowedBooksSet.getBorrowedBooks();
        ExpiredBorrowingConfirmation expiredBorrowingConfirmation = new ExpiredBorrowingConfirmation(
            borrowedBooksSet.getEmail(), borrowedBooksSet.getFullName(), books
        );

        rabbitTemplate.convertAndSend(exchangeName, expirationRoutingKeyName, expiredBorrowingConfirmation);
        return "Expired confirmation: " + borrowedBooksSet;
    }
}
