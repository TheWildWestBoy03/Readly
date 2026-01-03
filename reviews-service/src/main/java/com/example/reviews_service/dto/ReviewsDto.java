package com.example.reviews_service.dto;

import lombok.Data;

@Data
public class ReviewsDto {
    public String title;
    public String body;
    public Integer rating;
    public Long userId;
    public Long bookId;
}
