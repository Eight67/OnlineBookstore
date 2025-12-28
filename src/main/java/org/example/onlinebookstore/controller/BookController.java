package org.example.onlinebookstore.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.onlinebookstore.common.ApiResponse;
import org.example.onlinebookstore.common.CurrentUser;
import org.example.onlinebookstore.domain.view.BookPublicView;
import org.example.onlinebookstore.service.BookService;
import org.example.onlinebookstore.service.dto.BookDetailDto;
import org.example.onlinebookstore.service.dto.RateBookRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @GetMapping("/search")
    public ApiResponse<List<BookPublicView>> search(@RequestParam(required = false) String keyword,
                                                   @RequestParam(required = false) String type) {
        return ApiResponse.success(bookService.searchBooks(keyword, type));
    }

    @GetMapping("/{id}")
    public ApiResponse<BookDetailDto> detail(@PathVariable Long id, @RequestAttribute(value = "currentUser", required = false) CurrentUser currentUser) {
        Long userId = currentUser == null ? null : currentUser.getId();
        return ApiResponse.success(bookService.getBookDetail(id, userId));
    }

    @PostMapping("/rate")
    public ApiResponse<Void> rate(@RequestAttribute("currentUser") CurrentUser currentUser,
                                  @Valid @RequestBody RateBookRequest request) {
        bookService.rateBook(currentUser.getId(), request.getBookId(), request.getRating());
        return ApiResponse.successMessage("感谢评分");
    }
}
