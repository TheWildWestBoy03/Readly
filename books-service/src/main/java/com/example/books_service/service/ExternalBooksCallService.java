package com.example.books_service.service;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import com.example.books_service.dao.Book;
import com.example.books_service.dao.Stock;
import com.example.books_service.dto.AuthorDto;
import com.example.books_service.dto.SubjectResponse;
import com.example.books_service.dto.WorkDto;
import com.example.books_service.repositories.StockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import com.example.books_service.repositories.BookRepository;

@Service
@RequiredArgsConstructor
public class ExternalBooksCallService {
    private final RestClient restClient;
    private final BookRepository booksRepository;
    private final StockRepository stockRepository;

    public void handleAddingExternalBooks() {
        final String booksUri = "https://openlibrary.org/subjects/fiction.json?limit=50";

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
            Book book = new Book(title, authorName, coverUrl, "fiction", work.getFirstPublicationYear(),
                                    stock, ThreadLocalRandom.current().nextDouble(10, 100));

            if (booksRepository.findByTitle(title).isEmpty()) {
                Book savedBook = booksRepository.save(book);

                try {
                    stockRepository.save(new Stock(savedBook.getId(), stock));
                } catch (Exception e) {
                    System.out.println("EXCEPTION HEREEEEEEEEEEEEEEEEEEEEEEEEEEEE " + e.getMessage());
                }
            }
        }
    }
}
