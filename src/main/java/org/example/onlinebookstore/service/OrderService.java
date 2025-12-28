package org.example.onlinebookstore.service;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.example.onlinebookstore.common.BusinessException;
import org.example.onlinebookstore.common.CurrentUser;
import org.example.onlinebookstore.common.SessionAttributes;
import org.example.onlinebookstore.domain.entity.Address;
import org.example.onlinebookstore.domain.entity.Order;
import org.example.onlinebookstore.domain.entity.OrderItem;
import org.example.onlinebookstore.domain.entity.User;
import org.example.onlinebookstore.domain.view.OrderDetailView;
import org.example.onlinebookstore.domain.view.UserOrderSummaryView;
import org.example.onlinebookstore.repository.AddressRepository;
import org.example.onlinebookstore.repository.BookRepository;
import org.example.onlinebookstore.repository.OrderDetailViewRepository;
import org.example.onlinebookstore.repository.OrderItemRepository;
import org.example.onlinebookstore.repository.OrderRepository;
import org.example.onlinebookstore.repository.UserOrderSummaryViewRepository;
import org.example.onlinebookstore.repository.UserRepository;
import org.example.onlinebookstore.service.dto.CartItemDto;
import org.example.onlinebookstore.service.dto.OrderDetailDto;
import org.example.onlinebookstore.service.dto.OrderSummaryDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final BookRepository bookRepository;
    private final AddressRepository addressRepository;
    private final UserOrderSummaryViewRepository userOrderSummaryViewRepository;
    private final OrderDetailViewRepository orderDetailViewRepository;
    private final UserRepository userRepository;
    private final HttpSession httpSession;

    @Transactional
    public CheckoutResult checkout(CurrentUser currentUser, Long addressId) {
        Map<Long, CartItemDto> cartMap = getCartMap(currentUser.getId());
        if (cartMap.isEmpty()) {
            throw new BusinessException(400, "购物车为空");
        }
        Address address = addressRepository.findByIdAndUserId(addressId, currentUser.getId())
            .orElseThrow(() -> new BusinessException(403, "非法地址"));
        BigDecimal totalPrice = cartMap.values().stream()
            .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        User user = userRepository.findById(currentUser.getId())
            .orElseThrow(() -> new BusinessException(401, "未登录"));
        if (user.getBalance().compareTo(totalPrice) < 0) {
            throw new BusinessException(400, "余额不足");
        }
        Order order = new Order();
        order.setUserId(currentUser.getId());
        order.setTotalPrice(totalPrice);
        order.setRecipientName(address.getRecipientName());
        order.setRecipientPhone(address.getPhoneNumber());
        order.setShippingAddress(address.getAddressDetail());
        order.setStatus("SUCCESS");
        order.setCreateTime(LocalDateTime.now());
        Order savedOrder = orderRepository.save(order);
        cartMap.values().forEach(item -> {
            int updated = bookRepository.deductStock(item.getBookId(), item.getQuantity());
            if (updated == 0) {
                throw new BusinessException(400, "库存不足");
            }
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(savedOrder.getId());
            orderItem.setBookId(item.getBookId());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setPriceAtPurchase(item.getPrice());
            orderItemRepository.save(orderItem);
        });
        user.setBalance(user.getBalance().subtract(totalPrice));
        userRepository.save(user);
        cartMap.clear();
        return new CheckoutResult(savedOrder.getId(), savedOrder.getTotalPrice());
    }

    public List<OrderSummaryDto> getUserOrders(Long userId) {
        List<UserOrderSummaryView> views = userOrderSummaryViewRepository.findByUserIdOrderByCreateTimeDesc(userId);
        List<OrderSummaryDto> summaries = new ArrayList<>();
        for (UserOrderSummaryView view : views) {
            OrderSummaryDto dto = new OrderSummaryDto();
            dto.setOrderId(view.getOrderId());
            dto.setTotalPrice(view.getTotalPrice());
            dto.setStatus(view.getStatus());
            dto.setCreateTime(view.getCreateTime());
            dto.setBookCount(view.getBookCount());
            summaries.add(dto);
        }
        return summaries;
    }

    public List<OrderDetailDto> getOrderDetails(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new BusinessException(404, "订单不存在"));
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权查看该订单");
        }
        List<OrderDetailView> views = orderDetailViewRepository.findByOrderId(orderId);
        List<OrderDetailDto> details = new ArrayList<>();
        for (OrderDetailView view : views) {
            OrderDetailDto dto = new OrderDetailDto();
            dto.setOrderId(view.getOrderId());
            dto.setUserId(view.getUserId());
            dto.setCreateTime(view.getCreateTime());
            dto.setTotalPrice(view.getTotalPrice());
            dto.setStatus(view.getStatus());
            dto.setRecipientName(view.getRecipientName());
            dto.setRecipientPhone(view.getRecipientPhone());
            dto.setShippingAddress(view.getShippingAddress());
            dto.setBookId(view.getBookId());
            dto.setBookTitle(view.getBookTitle());
            dto.setQuantity(view.getQuantity());
            dto.setPriceAtPurchase(view.getPriceAtPurchase());
            dto.setItemSubTotal(view.getItemSubTotal());
            dto.setBookCover(view.getBookCover());
            dto.setSellerId(view.getSellerId());
            details.add(dto);
        }
        return details;
    }

    private Map<Long, CartItemDto> getCartMap(Long userId) {
        Map<Long, Map<Long, CartItemDto>> userCarts = (Map<Long, Map<Long, CartItemDto>>) httpSession.getAttribute(SessionAttributes.CART);
        if (userCarts == null) {
            userCarts = new ConcurrentHashMap<>();
            httpSession.setAttribute(SessionAttributes.CART, userCarts);
        }
        return userCarts.computeIfAbsent(userId, key -> new ConcurrentHashMap<>());
    }

    public record CheckoutResult(Long orderId, BigDecimal totalPrice) { }
}
