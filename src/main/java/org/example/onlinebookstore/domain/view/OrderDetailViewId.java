package org.example.onlinebookstore.domain.view;

import java.io.Serializable;
import java.util.Objects;

public class OrderDetailViewId implements Serializable {
    private Long orderId;
    private Long bookId;

    public OrderDetailViewId() {
    }

    public OrderDetailViewId(Long orderId, Long bookId) {
        this.orderId = orderId;
        this.bookId = bookId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        OrderDetailViewId that = (OrderDetailViewId) o;
        return Objects.equals(orderId, that.orderId) && Objects.equals(bookId, that.bookId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId, bookId);
    }
}

