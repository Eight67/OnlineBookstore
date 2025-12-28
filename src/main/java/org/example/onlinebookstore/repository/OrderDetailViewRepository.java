package org.example.onlinebookstore.repository;

import org.example.onlinebookstore.domain.view.OrderDetailView;
import org.example.onlinebookstore.domain.view.OrderDetailViewId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderDetailViewRepository extends JpaRepository<OrderDetailView, OrderDetailViewId> {
    List<OrderDetailView> findByOrderId(Long orderId);
}
