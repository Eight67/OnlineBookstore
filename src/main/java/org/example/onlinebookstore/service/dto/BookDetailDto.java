package org.example.onlinebookstore.service.dto;

import lombok.Data;

@Data
public class BookDetailDto {
    private Long bookId;
    private String isbn;
    private String title;
    private String author;
    private String category;
    private Double price;
    private Integer stockQuantity;
    private String coverImage;
    private String description;
    private Long sellerId;
    private Double averageRating;
    private Integer myRating;
}

