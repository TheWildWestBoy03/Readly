package com.example.books_service.service;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import com.example.books_service.dao.Book;
import com.example.books_service.dao.elastic.BookIndex;
import com.example.books_service.dao.Stock;
import com.example.books_service.dto.AuthorDto;
import com.example.books_service.dto.SubjectResponse;
import com.example.books_service.dto.WorkDto;
import com.example.books_service.repositories.StockRepository;
import com.example.books_service.repositories.elastic.BookElasticRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import com.example.books_service.repositories.BookRepository;

@Service
@RequiredArgsConstructor
public class ExternalBooksCallService {
    private static final Logger log = LoggerFactory.getLogger(ExternalBooksCallService.class);
    private final RestClient restClient;
    private final BookRepository booksRepository;
    private final StockRepository stockRepository;
    private final BookElasticRepository elasticRepository;

    public void addBooksFromGenericUri(String booksUri, String subject) {
        SubjectResponse response = restClient.get()
                .uri(booksUri).retrieve().body(SubjectResponse.class);
        System.out.println(response);

        assert response != null;
        List<WorkDto> works = (List<WorkDto>) response.getWorks();
        for (WorkDto work: works) {
            String title = work.getTitle();
            List<AuthorDto> authors = work.getAuthors();

            String authorName;
            if (!authors.isEmpty()) {
                authorName = authors.get(0).getName();
            } else {
                authorName = "No one knows";
            }

            String coverUrl = new String("https://covers.openlibrary.org/b/id/" + work.getCoverId() + "-M.jpg");
            Integer stock = 10;
            Book book = new Book(title, authorName, coverUrl, subject, work.getFirstPublicationYear(),
                    stock, ThreadLocalRandom.current().nextDouble(10, 100));

            if (booksRepository.findByTitle(title).isEmpty()) {
                Book savedBook = booksRepository.save(book);

                try {
                    stockRepository.save(new Stock(savedBook.getId(), stock));
                } catch (Exception e) {
                    System.out.println("EXCEPTION HEREEEEEEEEEEEEEEEEEEEEEEEEEEEE " + e.getMessage());
                }

                try {
                    BookIndex bookIndex = BookIndex.builder()
                            .id(savedBook.getId().toString())
                            .title(savedBook.getTitle())
                            .author(savedBook.getAuthor())
                            .cover(savedBook.getCover())
                            .genre(savedBook.getGenre())
                            .firstPublishYear(savedBook.getFirst_publish_year())
                            .price(savedBook.getPrice())
                            .build();

                    elasticRepository.save(bookIndex);
                    System.out.println("Successfully indexed book in Elastic: " + title);
                } catch (Exception e) {
                    System.err.println("Elasticsearch Indexing Error: " + e.getMessage());
                }
            }
        }
    }

    public void handleAddingExternalBooks(String genre, Integer offset) {
        final String booksUri = "https://openlibrary.org/subjects/"+ genre + ".json?limit=1000" + "&offset=" + String.valueOf(offset);

        addBooksFromGenericUri(booksUri, genre);
    }

    public String updateStocks(Long bookId, Integer stock) {
        Book updatableBook = this.booksRepository.findById(bookId).orElse(null);

        if (updatableBook != null) {
            updatableBook.setStock(stock);
            this.booksRepository.save(updatableBook);

            return "Book stock updated";
        }

        return "No book found";
    }

    public String updateAllStocks(Integer stock) {
        List<Book> books = this.booksRepository.findAll();

        List<Stock> stocks = new ArrayList<>();
        for (Book book : books) {
            book.setStock(stock);
            stocks.add(new Stock(book.getId(), stock));
        }

        this.booksRepository.saveAll(books);
        this.stockRepository.saveAll(stocks);

        return "All updated";
    }

    public Long getBookPopularity(String title) {
        final String titleBookQuery = "/api/v1/books/get-book-db/" + title;
        final String uri = "http://prometheus:9090/api/v1/query?query=sum(increase(http_server_requests_seconds_count{status=\"200\", method=\"GET\", uri=" + "\"" + titleBookQuery + "\"" + "}[5m]))";

        Long accesses = restClient.get()
                .uri(uri).retrieve().body(Long.class);
        log.info("ACCESS", "Accessele tuturor aici sunt: " + accesses);
        return accesses;
    }
}
