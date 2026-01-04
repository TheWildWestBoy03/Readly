package com.example.shopping_cart_service.dao;


import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.index.Indexed;

@AllArgsConstructor
@NoArgsConstructor
@Data
@RedisHash("Book")
public class Book {
    @Id
    @Indexed
    private Long id;
    private String name;
    private Double price;
    private Integer stock;
    private String author;
    private String cover;
}
