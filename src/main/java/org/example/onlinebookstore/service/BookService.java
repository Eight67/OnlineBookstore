package org.example.onlinebookstore.service;

import lombok.RequiredArgsConstructor;
import org.example.onlinebookstore.common.BusinessException;
import org.example.onlinebookstore.domain.entity.BookRating;
import org.example.onlinebookstore.domain.view.BookPublicView;
import org.example.onlinebookstore.repository.BookPublicViewRepository;
import org.example.onlinebookstore.repository.BookRatingRepository;
import org.example.onlinebookstore.repository.OrderItemRepository;
import org.example.onlinebookstore.service.dto.BookDetailDto;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookPublicViewRepository bookPublicViewRepository;
    private final BookRatingRepository bookRatingRepository;
    private final OrderItemRepository orderItemRepository;

    public List<BookPublicView> searchBooks(String keyword, String type) {
        if (keyword == null || keyword.isBlank()) {
            return bookPublicViewRepository.findAll();
        }
        String searchType = type == null ? "title" : type;
        return switch (searchType) {
            case "author" -> bookPublicViewRepository.findByAuthorContainingIgnoreCase(keyword);
            case "category" -> bookPublicViewRepository.findByCategoryContainingIgnoreCase(keyword);
            default -> bookPublicViewRepository.findByTitleContainingIgnoreCase(keyword);
        };
    }

    public BookDetailDto getBookDetail(Long bookId, Long currentUserId) {
        BookPublicView book = bookPublicViewRepository.findById(bookId)
            .orElseThrow(() -> new BusinessException(404, "书籍不存在"));
        BookDetailDto dto = new BookDetailDto();
        dto.setBookId(book.getBookId());
        dto.setIsbn(book.getIsbn());
        dto.setTitle(book.getTitle());
        dto.setAuthor(book.getAuthor());
        dto.setCategory(book.getCategory());
        dto.setPrice(book.getPrice());
        dto.setStockQuantity(book.getStockQuantity());
        dto.setCoverImage(book.getCoverImage());
        dto.setDescription(book.getDescription());
        dto.setSellerId(book.getSellerId());
        dto.setAverageRating(book.getAverageRating());
        if (currentUserId != null) {
            bookRatingRepository.findByUserIdAndBookId(currentUserId, bookId)
                .map(BookRating::getRating)
                .ifPresent(dto::setMyRating);
        }
        return dto;
    }

    @Transactional
    public void rateBook(Long userId, Long bookId, Integer rating) {
        if (rating == null || rating < 1 || rating > 5) {
            throw new BusinessException(400, "评分只能是1-5星");
        }
        if (orderItemRepository.countUserPurchased(userId, bookId) == 0) {
            throw new BusinessException(403, "未购买无法评分");
        }
        if (bookRatingRepository.existsByUserIdAndBookId(userId, bookId)) {
            throw new BusinessException(400, "请勿重复评分");
        }
        BookRating bookRating = new BookRating();
        bookRating.setUserId(userId);
        bookRating.setBookId(bookId);
        bookRating.setRating(rating);
        try {
            bookRatingRepository.save(bookRating);
        } catch (DuplicateKeyException ex) {
            throw new BusinessException(400, "您已评价过该书");
        }
    }
}
