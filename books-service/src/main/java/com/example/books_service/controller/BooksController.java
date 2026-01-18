package com.example.books_service.controller;

import com.example.books_service.dao.Book;
import com.example.books_service.dao.elastic.BookIndex;
import com.example.books_service.dao.Stock;
import com.example.books_service.dto.BookDto;
import com.example.books_service.dto.ShoppingCartBookDto;
import com.example.books_service.repositories.StockRepository;
import com.example.books_service.repositories.elastic.BookElasticRepository;
import com.example.books_service.service.BooksService;
import com.example.books_service.service.ExternalBooksCallService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import com.example.books_service.repositories.BookRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/books")
public class BooksController {
    private final BooksService booksService;
    public final BookRepository bookRepository;
    public final StockRepository stockRepository;
    public final ExternalBooksCallService externalBooksCallService;
    public final BookElasticRepository bookElasticRepository;

    public BooksController(BookRepository bookRepository, ExternalBooksCallService externalBooksCallService,
                           StockRepository stockRepository, BookElasticRepository bookElasticRepository, BooksService booksService) {
        this.bookRepository = bookRepository;
        this.stockRepository = stockRepository;
        this.externalBooksCallService = externalBooksCallService;
        this.bookElasticRepository = bookElasticRepository;
        this.booksService = booksService;
    }

    @PreAuthorize("hasRole('client-author')")
    @PostMapping("/add-new-book")
    public ResponseEntity<String> addNewBook(@RequestBody BookDto book) {
        return new ResponseEntity<>(booksService.addBook(book), HttpStatus.OK);
    }

    @PreAuthorize("hasRole('client-author')")
    @GetMapping("/get-author-books")
    public ResponseEntity<List<Book>> books(JwtAuthenticationToken jwt) {
        return new ResponseEntity<>(booksService.getAuthorBooks(jwt.getToken().getClaimAsString("name")), HttpStatus.OK);
    }

    @GetMapping("/get-best-books")
    public ResponseEntity<List<Book>> getBestBooks() {
        List<Book> bestBooks = bookRepository.findAll().stream().limit(12).toList();
        return new ResponseEntity<>(bestBooks, HttpStatus.OK);
    }

    @GetMapping("/get-books")
    public ResponseEntity<List<Book>> getBooks() {
        List<Book> bookList = bookRepository.findAll().stream().limit(50).toList();
        return new ResponseEntity<>(bookList, HttpStatus.OK);
    }

    @PostMapping("/add-books")
    @PreAuthorize("hasRole('client-admin')")
    public ResponseEntity<String> addBooks(@RequestParam String genre, @RequestParam Integer offset) {
        try {
            this.externalBooksCallService.handleAddingExternalBooks(genre, offset);
            return new ResponseEntity<>("Books added ok", HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PreAuthorize("hasRole('client-admin')")
    @PostMapping("/sync-elastic-with-main")
    public ResponseEntity<String> syncElasticWithMain() {
        List<Book> bookList = bookRepository.findAll();
        bookElasticRepository.deleteAll();
        List<BookIndex> indexes = bookList.stream().map((savedBook) -> BookIndex.builder()
                .id(savedBook.getId().toString())
                .title(savedBook.getTitle())
                .author(savedBook.getAuthor())
                .cover(savedBook.getCover())
                .genre(savedBook.getGenre())
                .firstPublishYear(savedBook.getFirst_publish_year())
                .price(savedBook.getPrice())
                .build()).toList();

        bookElasticRepository.saveAll(indexes);

        return new ResponseEntity<>("Books added ok", HttpStatus.OK);
    }

    @GetMapping("/get-not-secured")
    public String getRawToken(JwtAuthenticationToken auth) {
        return (auth != null) ? auth.getToken().getTokenValue() : "No token provided";
    }

    @GetMapping("/get-stocks")
    @PreAuthorize("hasRole('client-admin')")
    public ResponseEntity<List<Stock>> getStocks() {
        Iterable<Stock> iterableStocks = this.stockRepository.findAll();
        List<Stock> stocks = new ArrayList<>();

        for (Stock stock : iterableStocks) {
            stocks.add(stock);
        }

        return new ResponseEntity<>(stocks, HttpStatus.OK);
    }

    @GetMapping("/get-stocks/{id}")
    @PreAuthorize("hasRole('client-admin')")
    public ResponseEntity<Stock> getStock(@PathVariable Long id) {
        Stock iterableStocks = this.stockRepository.findById(id).orElse(null);

        return new ResponseEntity<>(iterableStocks, HttpStatus.OK);
    }

    @PutMapping("/update")
    public ResponseEntity<String> updateStock(@RequestBody ShoppingCartBookDto book) {
        Book correspondingBook = this.bookRepository.findById(book.getId()).orElse(null);

        if (correspondingBook == null) {
            return new ResponseEntity<>("No book with this id", HttpStatus.OK);
        }

        correspondingBook.setStock(correspondingBook.getStock() - book.getStock());
        this.bookRepository.save(correspondingBook);
        return new ResponseEntity<>("Book stock updated properly", HttpStatus.OK);
    }

    @GetMapping("/get-book/{name}")
    public ResponseEntity<BookIndex> getBookById(@PathVariable String name) {
        List<BookIndex> books = this.bookElasticRepository.findByTitle(name);

        if (books.isEmpty()) {
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(books.get(0), HttpStatus.OK);
    }

    @GetMapping("/get-book-db/{name}")
    public ResponseEntity<Book> getBookFromDb(@PathVariable String name) {
        List<Book> books = this.bookRepository.findByTitle(name);

        if (books.isEmpty()) {
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(books.get(0), HttpStatus.OK);
    }

    @PostMapping("/restock")
    public ResponseEntity<String> restockBooks(@RequestParam Long bookId, @RequestBody Integer stock) {
        return new ResponseEntity<>(this.externalBooksCallService.updateStocks(bookId, stock),  HttpStatus.OK);
    }

    @PostMapping("/restock-all")
    public ResponseEntity<String> restockBook(@RequestBody Integer stock) {
        return new ResponseEntity<>(this.externalBooksCallService.updateAllStocks(stock), HttpStatus.OK);
    }

    @PreAuthorize("hasRole('client-author')")
    @GetMapping("/get-popularity/{title}")
    public ResponseEntity<Long> getPopularity(@PathVariable String title) {
        return new ResponseEntity<Long>(this.externalBooksCallService.getBookPopularity(title), HttpStatus.OK);
    }
}
