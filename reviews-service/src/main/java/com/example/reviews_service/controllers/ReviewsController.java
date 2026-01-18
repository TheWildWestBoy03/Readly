package com.example.reviews_service.controllers;

import com.example.reviews_service.dao.Book;
import com.example.reviews_service.dao.Review;
import com.example.reviews_service.dao.User;
import com.example.reviews_service.dto.OutputReviewDto;
import com.example.reviews_service.dto.ReviewsDto;
import com.example.reviews_service.repositories.BookRepository;
import com.example.reviews_service.repositories.ReviewsRepository;
import com.example.reviews_service.repositories.UserRepository;
import com.example.reviews_service.service.ReviewsService;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reviews")
public class ReviewsController {
    private final ReviewsService reviewsService;
    private final ReviewsRepository reviewsRepository;

    public ReviewsController(ReviewsService reviewsService, ReviewsRepository reviewsRepository,
                             UserRepository userRepository, BookRepository bookRepository) {
        this.reviewsService = reviewsService;
        this.reviewsRepository = reviewsRepository;
    }

    @GetMapping("/reviews/books/{bookId}")
    public ResponseEntity<List<OutputReviewDto>> getReviewsByBook(@PathVariable Long bookId) {
        List<Review> reviews = this.reviewsRepository.findByBookId(bookId);

        List<OutputReviewDto> finalReviews;
        finalReviews = reviews.stream().map((review) -> new OutputReviewDto(review.getId(), review.getUser().getUsername(), review.getTitle(), review.getBody(), review.getRating())).toList();

        return new ResponseEntity<>(finalReviews, HttpStatus.OK);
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
            return new ResponseEntity<>("ok", HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PreAuthorize("hasRole('client-admin')")
    @DeleteMapping("/reviews/delete-admin/{id}")
    public ResponseEntity<String> deleteReviewAdmin(@PathVariable Long id) {
        reviewsRepository.deleteById(id);
        return ResponseEntity.ok().body("Review deleted successfully by admin!");
    }

    @PreAuthorize("hasRole('client-admin')")
    @DeleteMapping("/reviews/delete-admin")
    public ResponseEntity<String> deleteReviewsAdmin() {
        reviewsRepository.deleteAll();
        return ResponseEntity.ok().body("All Reviews deleted successfully!");
    }

    @GetMapping("/reviews")
    public ResponseEntity<List<OutputReviewDto>> getAllReviews() {
        List<Review> reviews = this.reviewsRepository.findAll();

        List<OutputReviewDto> finalReviews;
        finalReviews = reviews.stream().map((review) -> new OutputReviewDto(review.getId(), review.getUser().getUsername(), review.getTitle(), review.getBody(), review.getRating())).toList();

        return new ResponseEntity<>(finalReviews, HttpStatus.OK);
    }

    @PreAuthorize("hasRole('client-admin')")
    @DeleteMapping("/reviews/delete/{id}")
    public ResponseEntity<String> deleteReview(@PathVariable Long id) {
        try {
            return ResponseEntity.ok().body(reviewsService.deleteReview(id));
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }
}
