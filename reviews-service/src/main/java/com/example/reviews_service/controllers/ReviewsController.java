package com.example.reviews_service.controllers;

import com.example.reviews_service.dao.Book;
import com.example.reviews_service.dao.Review;
import com.example.reviews_service.dao.User;
import com.example.reviews_service.dto.ReviewsDto;
import com.example.reviews_service.repositories.BookRepository;
import com.example.reviews_service.repositories.ReviewsRepository;
import com.example.reviews_service.repositories.UserRepository;
import com.example.reviews_service.service.ReviewsService;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class ReviewsController {
    private final ReviewsService reviewsService;
    private final ReviewsRepository reviewsRepository;

    public ReviewsController(ReviewsService reviewsService, ReviewsRepository reviewsRepository) {
        this.reviewsService = reviewsService;
        this.reviewsRepository = reviewsRepository;
    }

    @GetMapping("/reviews/books/{bookId}")
    public ResponseEntity<List<Review>> getReviewsByBook(@PathVariable Long bookId) {
        List<Review> reviews = this.reviewsRepository.findByBookId(bookId);
        return new ResponseEntity<>(reviews, HttpStatus.OK);
    }

    @GetMapping("/reviews/users/{userId}")
    public ResponseEntity<List<Review>> getReviewsByUser(@PathVariable Long userId) {
        List<Review> reviews = this.reviewsRepository.findByBookId(userId);
        return new ResponseEntity<>(reviews, HttpStatus.OK);
    }

    @PostMapping("/reviews/add")
    public ResponseEntity<?> addReview(@RequestBody ReviewsDto review) {
        try {
            Review savedReview = reviewsService.saveReview(review);
            return new ResponseEntity<>(savedReview, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/reviews")
    public ResponseEntity<List<Review>> getAllReviews() {
        List<Review> reviews = this.reviewsRepository.findAll();
        return new ResponseEntity<>(reviews, HttpStatus.OK);
    }
}
