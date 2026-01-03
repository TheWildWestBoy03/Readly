package com.example.reviews_service.repositories;

import com.example.reviews_service.dao.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewsRepository extends JpaRepository<Review, Integer> {
    List<Review> findByUserId(Long userId);
    List<Review> findByBookId(Long bookId);
    List<Review> findByBookIdAndUserId(Long bookId, Long userId);
    List<Review> findByTitle(String title);
}
