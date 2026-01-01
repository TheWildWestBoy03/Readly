package com.example.books_service.repositories;

import com.example.books_service.dao.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    public List<Book> findByAuthor(String author);
    public List<Book> findByTitle(String title);
}
