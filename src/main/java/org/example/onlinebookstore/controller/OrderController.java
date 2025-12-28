package org.example.onlinebookstore.controller;

import lombok.RequiredArgsConstructor;
import org.example.onlinebookstore.common.ApiResponse;
import org.example.onlinebookstore.common.CurrentUser;
import org.example.onlinebookstore.service.OrderService;
import org.example.onlinebookstore.service.dto.OrderDetailDto;
import org.example.onlinebookstore.service.dto.OrderSummaryDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/checkout")
    public ApiResponse<OrderService.CheckoutResult> checkout(@RequestAttribute("currentUser") CurrentUser currentUser,
                                                             @RequestBody Map<String, Object> body) {
        Long addressId = Long.valueOf(body.get("addressId").toString());
        return ApiResponse.success(orderService.checkout(currentUser, addressId));
    }

    @GetMapping("/my-orders")
    public ApiResponse<List<OrderSummaryDto>> myOrders(@RequestAttribute("currentUser") CurrentUser currentUser) {
        return ApiResponse.success(orderService.getUserOrders(currentUser.getId()));
    }

    @GetMapping("/detail")
    public ApiResponse<List<OrderDetailDto>> orderDetail(@RequestAttribute("currentUser") CurrentUser currentUser,
                                                         @RequestParam Long orderId) {
        return ApiResponse.success(orderService.getOrderDetails(orderId, currentUser.getId()));
    }
}
