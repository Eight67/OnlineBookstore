package org.example.onlinebookstore.controller;

import lombok.RequiredArgsConstructor;
import org.example.onlinebookstore.common.ApiResponse;
import org.example.onlinebookstore.common.CurrentUser;
import org.example.onlinebookstore.domain.entity.User;
import org.example.onlinebookstore.repository.UserRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserMockController {

    private final UserRepository userRepository;
    private final HttpSession httpSession;

    @PostMapping("/login")
    public ApiResponse<CurrentUser> mockLogin(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        if (username == null || username.isBlank()) {
            return ApiResponse.<CurrentUser>error(400, "用户名不能为空", null);
        }
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("用户不存在: " + username));
        CurrentUser currentUser = new CurrentUser(user.getId(), user.getUsername(), user.getRole());
        httpSession.setAttribute("currentUser", currentUser);
        return ApiResponse.success(currentUser);
    }

    @PostMapping("/logout")
    public ApiResponse<Void> mockLogout() {
        httpSession.invalidate();
        return ApiResponse.successMessage("退出成功");
    }
}
