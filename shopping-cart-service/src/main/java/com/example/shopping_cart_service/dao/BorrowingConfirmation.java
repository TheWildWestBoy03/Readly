package com.example.shopping_cart_service.dao;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
public class BorrowingConfirmation {
    private String email;
    private String fullName;
    private List<Book> boughtBooks;
    private LocalDate borrowingDate = LocalDate.now();
}
