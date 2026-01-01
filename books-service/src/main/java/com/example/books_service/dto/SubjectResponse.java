package com.example.books_service.dto;

import lombok.Data;
import java.util.List;

@Data
public class SubjectResponse {
    private List<WorkDto> works;
}
