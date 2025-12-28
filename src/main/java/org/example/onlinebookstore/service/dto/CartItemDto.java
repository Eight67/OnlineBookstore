package org.example.onlinebookstore.service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItemDto {
    private Long bookId;
    private String title;
    private BigDecimal price;
    private Integer quantity;
    private String coverImage;
}

