package com.example.books_service.service;

import com.example.books_service.dao.Book;
import com.example.books_service.dao.Stock;
import com.example.books_service.dao.elastic.BookIndex;
import com.example.books_service.dto.BookDto;
import com.example.books_service.repositories.BookRepository;
import com.example.books_service.repositories.StockRepository;
import com.example.books_service.repositories.elastic.BookElasticRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class BooksService {
    private final BookRepository bookRepository;
    private final StockRepository stockRepository;
    private final BookElasticRepository bookElasticRepository;

    public String addBook(BookDto bookDto) {
        Book newBook = new Book(bookDto.getTitle(),
                                bookDto.getAuthor(),
                                bookDto.getCover(),
                                bookDto.getGenre(),
                                bookDto.getPublishYear(),
                                bookDto.getStock(),
                                bookDto.getPrice());

        Book savedBook = bookRepository.save(newBook);
        Stock newStock = new Stock(savedBook.getId(), savedBook.getStock());

        stockRepository.save(newStock);

        BookIndex bookIndex = BookIndex.builder()
                .id(savedBook.getId().toString())
                .title(savedBook.getTitle())
                .author(savedBook.getAuthor())
                .cover(savedBook.getCover())
                .genre(savedBook.getGenre())
                .firstPublishYear(savedBook.getFirst_publish_year())
                .price(savedBook.getPrice())
                .build();

        bookElasticRepository.save(bookIndex);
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
