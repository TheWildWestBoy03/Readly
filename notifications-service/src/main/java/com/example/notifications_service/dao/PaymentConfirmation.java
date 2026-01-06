package com.example.notifications_service.dao;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class PaymentConfirmation {
    private String email;
    private String fullName;
    private List<Book> boughtBooks;
}
