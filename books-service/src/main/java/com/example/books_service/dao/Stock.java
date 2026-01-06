package com.example.books_service.dao;

import org.springframework.data.annotation.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.index.Indexed;

@AllArgsConstructor
@Data
@NoArgsConstructor
@RedisHash(value = "Stock")
public class Stock {
    @Id
    @Indexed
    private Long id;
    private Integer stock;
}
