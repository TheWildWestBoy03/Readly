package com.example.books_service.dao.elastic;

import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.*;

@Data
@Builder
@Document(indexName = "books")
public class BookIndex {

    @Id
    private String id;

    @MultiField (
            mainField = @Field(type = FieldType.Text, analyzer = "standard"),
            otherFields = {
                    @InnerField(suffix = "keyword", type = FieldType.Keyword)
            }
    )
    private String title;

    @MultiField(
            mainField = @Field(type = FieldType.Text, analyzer = "standard"),
            otherFields = {
                    @InnerField(suffix = "keyword", type = FieldType.Keyword)
            }
    )
    private String author;

    @Field(type = FieldType.Text)
    private String cover;

    @Field(type = FieldType.Keyword)
    private String genre;

    @Field(type = FieldType.Integer, name = "publish_year")
    private Integer firstPublishYear;

    @Field(type = FieldType.Double)
    private Double price;
}