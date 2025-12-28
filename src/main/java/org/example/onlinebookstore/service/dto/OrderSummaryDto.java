package org.example.onlinebookstore.service.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderSummaryDto {
    private Long orderId;
    private BigDecimal totalPrice;
    private String status;
    private LocalDateTime createTime;
    private Long bookCount;
}

