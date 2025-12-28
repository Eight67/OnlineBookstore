package org.example.onlinebookstore.domain.view;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "v_order_detail")
@IdClass(OrderDetailViewId.class)
public class OrderDetailView {
    @Id
    @Column(name = "orderId")
    private Long orderId;
    @Id
    @Column(name = "bookId")
    private Long bookId;
    private Long userId;
    private LocalDateTime createTime;
    private BigDecimal totalPrice;
    private String status;
    private String recipientName;
    private String recipientPhone;
    private String shippingAddress;
    private String bookTitle;
    private Integer quantity;
    private BigDecimal priceAtPurchase;
    private BigDecimal itemSubTotal;
    private String bookCover;
    private Long sellerId;
}
