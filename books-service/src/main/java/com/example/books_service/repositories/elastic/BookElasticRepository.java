package com.example.books_service.repositories.elastic;

import com.example.books_service.dao.elastic.BookIndex;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import java.util.List;

public interface BookElasticRepository extends ElasticsearchRepository<BookIndex, String> {
    List<BookIndex> findByTitle(String title);
}