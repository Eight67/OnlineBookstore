package org.example.onlinebookstore.repository;

import org.example.onlinebookstore.domain.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, Long> {

    @Modifying
    @Query("update Book b set b.stockQuantity = b.stockQuantity - :quantity where b.id = :bookId and b.stockQuantity >= :quantity")
    int deductStock(@Param("bookId") Long bookId, @Param("quantity") Integer quantity);
}

