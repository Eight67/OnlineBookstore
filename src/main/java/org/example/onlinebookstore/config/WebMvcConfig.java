package org.example.onlinebookstore.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.onlinebookstore.common.CurrentUser;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.regex.Pattern;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new AuthInterceptor());
    }

    private static class AuthInterceptor implements HandlerInterceptor {
        private static final Set<String> PUBLIC_PATHS = Set.of(
            "/api/user/login",
            "/api/user/register",
            "/api/books/search"
        );
        private static final Pattern BOOK_DETAIL_PATTERN = Pattern.compile("/api/books/\\d+");

        @Override
        public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
            if (isPublicEndpoint(request)) {
                return true;
            }
            CurrentUser currentUser = (CurrentUser) request.getSession().getAttribute("currentUser");
            if (currentUser == null) {
                writeUnauthorized(response);
                return false;
            }
            request.setAttribute("currentUser", currentUser);
            return true;
        }

        private boolean isPublicEndpoint(HttpServletRequest request) {
            String uri = request.getRequestURI();
            if (PUBLIC_PATHS.contains(uri)) {
                return true;
            }
            return "GET".equalsIgnoreCase(request.getMethod()) && BOOK_DETAIL_PATTERN.matcher(uri).matches();
        }

        private void writeUnauthorized(HttpServletResponse response) throws IOException {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.getWriter().write("{\"code\":401,\"msg\":\"未登录\"}");
        }
    }
}
