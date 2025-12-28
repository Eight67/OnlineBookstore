package org.example.onlinebookstore.service.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderDetailDto {
    private Long orderId;
    private Long userId;
    private LocalDateTime createTime;
    private BigDecimal totalPrice;
    private String status;
    private String recipientName;
    private String recipientPhone;
    private String shippingAddress;
    private Long bookId;
    private String bookTitle;
    private Integer quantity;
    private BigDecimal priceAtPurchase;
    private BigDecimal itemSubTotal;
    private String bookCover;
    private Long sellerId;
}

