package com.example.books_service.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class WorkDto {
    private String title;
    @JsonProperty("first_publish_year")
    private Integer firstPublicationYear;

    @JsonProperty("cover_id")
    private Long coverId;
    private List<AuthorDto> authors;
}
