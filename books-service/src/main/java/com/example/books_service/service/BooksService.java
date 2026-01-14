package com.example.books_service.service;

import com.example.books_service.dao.Book;
import com.example.books_service.dto.BookDto;
import com.example.books_service.repositories.BookRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class BooksService {
    private final BookRepository bookRepository;

    public String addBook(BookDto bookDto) {
        Book newBook = new Book(bookDto.getTitle(),
                                bookDto.getAuthor(),
                                bookDto.getCover(),
                                bookDto.getGenre(),
                                bookDto.getPublishYear(),
                                bookDto.getStock(),
                                bookDto.getPrice());

        bookRepository.save(newBook);
        return "Book added successfully";
    }

    public List<Book> getAuthorBooks(String author) {
        Iterable<Book> books = bookRepository.findByAuthor(author);
        List<Book> bookList = new ArrayList<>();

        for (Book book : books) {
            bookList.add(book);
        }

        return bookList;
    }
}
