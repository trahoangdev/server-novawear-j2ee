package com.novawear.ecommerce_admin_api.repository;

import com.novawear.ecommerce_admin_api.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    Page<Comment> findByProductId(Long productId, Pageable pageable);

    long countByProductId(Long productId);

    @Query("SELECT AVG(c.rating) FROM Comment c WHERE c.product.id = :productId")
    Optional<Double> getAverageRatingByProductId(@Param("productId") Long productId);
}
