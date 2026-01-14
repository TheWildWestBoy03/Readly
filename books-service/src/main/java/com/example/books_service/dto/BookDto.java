package com.example.books_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BookDto {
    private String title;
    private String author;
    private String genre;
    private String cover;
    private Integer publishYear;
    private Integer stock;
    private Double price;
}
