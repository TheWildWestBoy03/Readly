package com.example.shopping_cart_service.dao;

import jakarta.persistence.Id;
import lombok.Data;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.index.Indexed;

import java.util.ArrayList;
import java.util.List;

@Data
@RedisHash(value = "BorrowingCart", timeToLive = 240)
public class BorrowingCart {
    @Id
    @Indexed
    private Long id;
    private List<Book> books;

    public BorrowingCart(Long id) {
        this.id = id;
        this.books = new ArrayList<>();
    }
}
