package org.example.onlinebookstore.repository;

import org.example.onlinebookstore.domain.view.BookPublicView;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookPublicViewRepository extends JpaRepository<BookPublicView, Long> {
    List<BookPublicView> findByTitleContainingIgnoreCase(String keyword);
    List<BookPublicView> findByAuthorContainingIgnoreCase(String keyword);
    List<BookPublicView> findByCategoryContainingIgnoreCase(String keyword);
    List<BookPublicView> findByIsbnContainingIgnoreCase(String keyword);
}
