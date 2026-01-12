package com.example.reviews_service.service;

import com.example.reviews_service.dao.Book;
import com.example.reviews_service.dao.Review;
import com.example.reviews_service.dao.User;
import com.example.reviews_service.dto.ReviewsDto;
import com.example.reviews_service.repositories.BookRepository;
import com.example.reviews_service.repositories.ReviewsRepository;
import com.example.reviews_service.repositories.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class ReviewsService {
    private ReviewsRepository reviewsRepository;
    private BookRepository bookRepository;
    private UserRepository userRepository;

    public ReviewsService(ReviewsRepository reviewsRepository, BookRepository bookRepository, UserRepository userRepository) {
        this.reviewsRepository = reviewsRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }


    public Review saveReview(ReviewsDto reviewsDto) {
        Book book = this.bookRepository.findById(reviewsDto.bookId).orElseThrow(RuntimeException::new);
        User user = this.userRepository.findById(reviewsDto.userId).orElseThrow(RuntimeException::new);

        Review newReview = new Review(reviewsDto.title, reviewsDto.body, reviewsDto.rating, user, book);
        book.getReviews().add(newReview);
        user.getReviewsList().add(newReview);

        Review finalReview = this.reviewsRepository.save(newReview);

        return finalReview;
    }
}
