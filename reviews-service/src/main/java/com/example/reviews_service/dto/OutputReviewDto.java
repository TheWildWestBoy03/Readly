package com.example.reviews_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OutputReviewDto {
    private Long id;
    private String username;
    private String title;
    private String body;
    private Integer rating;
}
