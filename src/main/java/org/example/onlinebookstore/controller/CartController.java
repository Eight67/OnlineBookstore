package org.example.onlinebookstore.controller;

import lombok.RequiredArgsConstructor;
import org.example.onlinebookstore.common.ApiResponse;
import org.example.onlinebookstore.common.CurrentUser;
import org.example.onlinebookstore.service.CartService;
import org.example.onlinebookstore.service.dto.CartItemDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ApiResponse<List<CartItemDto>> getCart(@RequestAttribute("currentUser") CurrentUser currentUser) {
        return ApiResponse.success(cartService.getCartItems(currentUser));
    }

    @PostMapping("/add")
    public ApiResponse<Void> add(@RequestAttribute("currentUser") CurrentUser currentUser,
                                 @RequestBody Map<String, Object> request) {
        Long bookId = Long.valueOf(request.get("bookId").toString());
        Integer quantity = Integer.valueOf(request.get("quantity").toString());
        cartService.addOrUpdateItem(currentUser, bookId, quantity);
        return ApiResponse.successMessage("已加入购物车");
    }

    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestAttribute("currentUser") CurrentUser currentUser,
                                    @RequestBody Map<String, Object> request) {
        Long bookId = Long.valueOf(request.get("bookId").toString());
        Integer quantity = Integer.valueOf(request.get("quantity").toString());
        cartService.updateQuantity(currentUser, bookId, quantity);
        return ApiResponse.successMessage("数量已更新");
    }

    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestAttribute("currentUser") CurrentUser currentUser,
                                    @RequestBody Map<String, Object> request) {
        Long bookId = Long.valueOf(request.get("bookId").toString());
        cartService.removeItem(currentUser, bookId);
        return ApiResponse.successMessage("删除成功");
    }
}
