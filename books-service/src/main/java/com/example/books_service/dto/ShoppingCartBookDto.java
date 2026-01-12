package com.example.books_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ShoppingCartBookDto {
    private Long id;
    private String title;
    private String author;
    private String cover;
    private Double price;
    private Integer stock;
    private Long userId;
}
