package com.example.reviews_service.service;

import com.example.reviews_service.dao.Book;
import com.example.reviews_service.dao.Review;
import com.example.reviews_service.dao.User;
import com.example.reviews_service.dto.ReviewsDto;
import com.example.reviews_service.repositories.BookRepository;
import com.example.reviews_service.repositories.ReviewsRepository;
import com.example.reviews_service.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Transactional
    public String deleteReview(Long id) {
        Review review = this.reviewsRepository.findById(id).orElseThrow(RuntimeException::new);
        Book book = review.getBook();
        User user = review.getUser();

        if (book != null) {
            book.getReviews().remove(review);
        }

        if (user != null) {
            user.getReviewsList().remove(review);
        }

        this.reviewsRepository.delete(review);
        this.reviewsRepository.flush();

        return "Review deleted";
    }
}
