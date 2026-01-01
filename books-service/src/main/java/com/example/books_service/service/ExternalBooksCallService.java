package com.example.books_service.service;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import com.example.books_service.dao.Book;
import com.example.books_service.dto.AuthorDto;
import com.example.books_service.dto.SubjectResponse;
import com.example.books_service.dto.WorkDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import com.example.books_service.repositories.BookRepository;

@Service
@RequiredArgsConstructor
public class ExternalBooksCallService {
    private final RestClient restClient;
    private final BookRepository booksRepository;

    public void handleAddingExternalBooks() throws Exception {
        final String booksUri = "https://openlibrary.org/subjects/fiction.json?limit=500";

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
            Book book = new Book(title, authorName, coverUrl, List.of("fiction"), work.getFirstPublicationYear());

            if (booksRepository.findByTitle(title).isEmpty()) {
                booksRepository.save(book);
            }
        }
    }
}
