package org.example.onlinebookstore.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
    private int code;
    private String msg;
    private T data;

    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder().code(200).msg("success").data(data).build();
    }

    public static ApiResponse<Void> successMessage(String message) {
        return ApiResponse.<Void>builder().code(200).msg(message).build();
    }

    public static ApiResponse<Void> error(int code, String message) {
        return ApiResponse.<Void>builder().code(code).msg(message).build();
    }

    public static <T> ApiResponse<T> error(int code, String message, T data) {
        return ApiResponse.<T>builder().code(code).msg(message).data(data).build();
    }
}
