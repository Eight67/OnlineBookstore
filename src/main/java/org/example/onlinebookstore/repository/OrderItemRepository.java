package org.example.onlinebookstore.repository;

import org.example.onlinebookstore.domain.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    List<OrderItem> findByOrderId(Long orderId);

    @Query(value = "SELECT COUNT(*) FROM orders o " +
        "JOIN order_items oi ON o.id = oi.order_id " +
        "WHERE o.user_id = :userId AND oi.book_id = :bookId AND o.status = 'SUCCESS'", nativeQuery = true)
    long countUserPurchased(@Param("userId") Long userId, @Param("bookId") Long bookId);
}
