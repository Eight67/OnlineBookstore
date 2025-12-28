package org.example.onlinebookstore.service.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RateBookRequest {
    @NotNull(message = "缺少图书ID")
    private Long bookId;

    @NotNull(message = "缺少评分")
    @Min(value = 1, message = "评分最少为1")
    @Max(value = 5, message = "评分最多为5")
    private Integer rating;
}

