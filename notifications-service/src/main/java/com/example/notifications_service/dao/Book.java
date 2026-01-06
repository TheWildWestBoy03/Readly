package com.example.notifications_service.dao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class Book {
    private Long id;
    private String name;
    private Double price;
    private Integer stock;
    private String author;
    private String cover;
}
