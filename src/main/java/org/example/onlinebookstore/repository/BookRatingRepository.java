package org.example.onlinebookstore.repository;

import org.example.onlinebookstore.domain.entity.BookRating;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BookRatingRepository extends JpaRepository<BookRating, Long> {
    Optional<BookRating> findByUserIdAndBookId(Long userId, Long bookId);
    boolean existsByUserIdAndBookId(Long userId, Long bookId);
}

