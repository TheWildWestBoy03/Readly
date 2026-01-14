package com.example.shopping_cart_service.dao;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class ExpiredBorrowingConfirmation {
    private String email;
    private String name;
    private List<Book> books;
}
