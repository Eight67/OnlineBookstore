package org.example.onlinebookstore.service;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.example.onlinebookstore.common.BusinessException;
import org.example.onlinebookstore.common.CurrentUser;
import org.example.onlinebookstore.common.SessionAttributes;
import org.example.onlinebookstore.domain.entity.Book;
import org.example.onlinebookstore.repository.BookRepository;
import org.example.onlinebookstore.service.dto.CartItemDto;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class CartService {

    private final BookRepository bookRepository;
    private final HttpSession httpSession;

    public List<CartItemDto> getCartItems(CurrentUser currentUser) {
        return new ArrayList<>(getCartMap(currentUser.getId()).values());
    }

    public void addOrUpdateItem(CurrentUser currentUser, Long bookId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new BusinessException(400, "数量必须大于0");
        }
        Book book = bookRepository.findById(bookId)
            .orElseThrow(() -> new BusinessException(404, "书籍不存在"));
        if (book.getStockQuantity() < quantity) {
            throw new BusinessException(400, "库存不足");
        }
        CartItemDto cartItem = new CartItemDto(
            bookId,
            book.getTitle(),
            BigDecimal.valueOf(book.getPrice()),
            quantity,
            book.getCoverImage()
        );
        getCartMap(currentUser.getId()).put(bookId, cartItem);
    }

    public void updateQuantity(CurrentUser currentUser, Long bookId, Integer quantity) {
        Map<Long, CartItemDto> cart = getCartMap(currentUser.getId());
        if (!cart.containsKey(bookId)) {
            throw new BusinessException(404, "购物车中没有该商品");
        }
        addOrUpdateItem(currentUser, bookId, quantity);
    }

    public void removeItem(CurrentUser currentUser, Long bookId) {
        getCartMap(currentUser.getId()).remove(bookId);
    }

    public void clearCart(CurrentUser currentUser) {
        getCartMap(currentUser.getId()).clear();
    }

    private Map<Long, CartItemDto> getCartMap(Long userId) {
        Map<Long, Map<Long, CartItemDto>> userCarts = (Map<Long, Map<Long, CartItemDto>>) httpSession.getAttribute(SessionAttributes.CART);
        if (userCarts == null) {
            userCarts = new ConcurrentHashMap<>();
            httpSession.setAttribute(SessionAttributes.CART, userCarts);
        }
        return userCarts.computeIfAbsent(userId, key -> new ConcurrentHashMap<>());
    }
}
