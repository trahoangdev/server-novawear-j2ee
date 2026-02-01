package com.novawear.ecommerce_admin_api.controller.admin;

import com.novawear.ecommerce_admin_api.dto.common.ApiResponse;
import com.novawear.ecommerce_admin_api.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/comments")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin - Comments", description = "Comment management (ADMIN only)")
public class AdminCommentController {

    private final CommentService commentService;

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete comment (spam)")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        commentService.deleteCommentAdmin(id);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
