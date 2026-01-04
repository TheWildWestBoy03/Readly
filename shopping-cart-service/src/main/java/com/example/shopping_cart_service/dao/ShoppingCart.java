package com.example.shopping_cart_service.dao;

import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.index.Indexed;

import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
@Data
@RedisHash(value = "ShoppingCart", timeToLive = 3600)
public class ShoppingCart {
    @Id
    @Indexed
    private Long id;
    private List<Book> books;

    public ShoppingCart(Long id) {
        this.id = id;
        this.books = new ArrayList<>();
    }
}
