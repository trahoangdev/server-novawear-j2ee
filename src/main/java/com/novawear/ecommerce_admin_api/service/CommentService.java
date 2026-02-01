package com.novawear.ecommerce_admin_api.service;

import com.novawear.ecommerce_admin_api.dto.comment.CommentRequest;
import com.novawear.ecommerce_admin_api.dto.comment.CommentResponse;
import com.novawear.ecommerce_admin_api.dto.common.PageResponse;
import com.novawear.ecommerce_admin_api.entity.Comment;
import com.novawear.ecommerce_admin_api.entity.Product;
import com.novawear.ecommerce_admin_api.entity.User;
import com.novawear.ecommerce_admin_api.exception.ResourceNotFoundException;
import com.novawear.ecommerce_admin_api.repository.CommentRepository;
import com.novawear.ecommerce_admin_api.repository.ProductRepository;
import com.novawear.ecommerce_admin_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CommentResponse addComment(Long userId, Long productId, CommentRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", productId));

        Comment comment = new Comment();
        comment.setUser(user);
        comment.setProduct(product);
        comment.setContent(request.getContent());
        comment.setRating(request.getRating());
        comment = commentRepository.save(comment);

        return toResponse(comment);
    }

    public PageResponse<CommentResponse> getProductComments(Long productId, int page, int size) {
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Product", productId);
        }
        Pageable pageable = PageRequest.of(page, size);
        Page<Comment> comments = commentRepository.findByProductId(productId, pageable);

        return PageResponse.<CommentResponse>builder()
                .content(comments.getContent().stream().map(this::toResponse).toList())
                .page(comments.getNumber())
                .size(comments.getSize())
                .totalElements(comments.getTotalElements())
                .totalPages(comments.getTotalPages())
                .first(comments.isFirst())
                .last(comments.isLast())
                .build();
    }

    public void deleteComment(Long commentId, Long userId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", commentId));
        if (!comment.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Comment", commentId);
        }
        commentRepository.delete(comment);
    }

    public void deleteCommentAdmin(Long commentId) {
        if (!commentRepository.existsById(commentId)) {
            throw new ResourceNotFoundException("Comment", commentId);
        }
        commentRepository.deleteById(commentId);
    }

    private CommentResponse toResponse(Comment c) {
        return CommentResponse.builder()
                .id(c.getId())
                .productId(c.getProduct().getId())
                .userId(c.getUser().getId())
                .userName(c.getUser().getFullName())
                .content(c.getContent())
                .rating(c.getRating())
                .createdAt(c.getCreatedAt())
                .build();
    }
}
