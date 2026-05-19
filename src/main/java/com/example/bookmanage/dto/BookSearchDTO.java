package com.example.bookmanage.dto;

import lombok.Data;

@Data
public class BookSearchDTO {

    private String keyword;

    private String category;

    private String author;

    private String publisher;

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}
