package com.novawear.ecommerce_admin_api.controller;

import com.novawear.ecommerce_admin_api.dto.comment.CommentRequest;
import com.novawear.ecommerce_admin_api.dto.comment.CommentResponse;
import com.novawear.ecommerce_admin_api.dto.common.ApiResponse;
import com.novawear.ecommerce_admin_api.dto.common.PageResponse;
import com.novawear.ecommerce_admin_api.service.CommentService;
import com.novawear.ecommerce_admin_api.util.AuthUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "Product Comments", description = "Comment APIs")
public class CommentController {

    private final CommentService commentService;

    @GetMapping("/{productId}/comments")
    @Operation(summary = "Get product comments (public)")
    public ResponseEntity<ApiResponse<PageResponse<CommentResponse>>> getComments(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<CommentResponse> comments = commentService.getProductComments(productId, page, size);
        return ResponseEntity.ok(ApiResponse.success(comments));
    }

    @PostMapping("/{productId}/comments")
    @Operation(summary = "Add comment (requires USER)")
    public ResponseEntity<ApiResponse<CommentResponse>> addComment(
            @PathVariable Long productId,
            @Valid @RequestBody CommentRequest request) {
        Long userId = AuthUtil.getCurrentUserId();
        CommentResponse comment = commentService.addComment(userId, productId, request);
        return ResponseEntity.ok(ApiResponse.success(comment));
    }

    @DeleteMapping("/{productId}/comments/{commentId}")
    @Operation(summary = "Delete own comment (requires USER)")
    public ResponseEntity<ApiResponse<Void>> deleteComment(
            @PathVariable Long productId,
            @PathVariable Long commentId) {
        Long userId = AuthUtil.getCurrentUserId();
        commentService.deleteComment(commentId, userId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
