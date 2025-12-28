package org.example.onlinebookstore.domain.view;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "v_user_orders")
public class UserOrderSummaryView {
    @Id
    private Long orderId;
    private Long userId;
    private LocalDateTime createTime;
    private BigDecimal totalPrice;
    private String status;
    private Long bookCount;
}
