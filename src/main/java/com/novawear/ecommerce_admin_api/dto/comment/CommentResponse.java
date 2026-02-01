package com.novawear.ecommerce_admin_api.dto.comment;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class CommentResponse {

    private Long id;
    private Long productId;
    private Long userId;
    private String userName;
    private String content;
    private Integer rating;
    private LocalDateTime createdAt;
}
