package org.example.onlinebookstore.domain.view;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "v_books_public")
public class BookPublicView {
    @Id
    @Column(name = "bookId")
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
}

