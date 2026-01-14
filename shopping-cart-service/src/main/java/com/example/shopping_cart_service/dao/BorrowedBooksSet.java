package com.example.shopping_cart_service.dao;

import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.index.Indexed;

import java.util.List;

@Data
@AllArgsConstructor
@RedisHash(value = "BorrowingSet", timeToLive = 30)
public class BorrowedBooksSet {
    @Id
    @Indexed
    private Long id;
    private List<Book> borrowedBooks;
    private String email;
    private String fullName;
}
