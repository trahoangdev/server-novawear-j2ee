package com.novawear.ecommerce_admin_api.service;

import com.novawear.ecommerce_admin_api.dto.common.PageResponse;
import com.novawear.ecommerce_admin_api.dto.product.ProductRequest;
import com.novawear.ecommerce_admin_api.dto.product.ProductResponse;
import com.novawear.ecommerce_admin_api.entity.Category;
import com.novawear.ecommerce_admin_api.entity.Product;
import com.novawear.ecommerce_admin_api.exception.ResourceNotFoundException;
import com.novawear.ecommerce_admin_api.repository.CategoryRepository;
import com.novawear.ecommerce_admin_api.repository.CommentRepository;
import com.novawear.ecommerce_admin_api.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final CommentRepository commentRepository;

    public PageResponse<ProductResponse> searchProducts(Long categoryId, String search,
                                                        BigDecimal minPrice, BigDecimal maxPrice,
                                                        boolean discountOnly, String sortBy,
                                                        int page, int size) {
        Sort sort = switch (sortBy != null ? sortBy : "newest") {
            case "price-low" -> Sort.by("price").ascending();
            case "price-high" -> Sort.by("price").descending();
            case "rating" -> Sort.by("id").descending(); // rating computed, fallback
            case "bestseller" -> Sort.by("id").descending();
            default -> Sort.by("id").descending();
        };

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Product> products = productRepository.searchProducts(
                categoryId, search, minPrice, maxPrice, discountOnly, pageable);

        return toPageResponse(products);
    }

    public ProductResponse getById(Long id) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
        return toResponse(p);
    }

    public ProductResponse create(ProductRequest request) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", request.getCategoryId()));

        Product product = new Product();
        product.setName(request.getName());
        product.setPrice(request.getPrice());
        product.setOriginalPrice(request.getOriginalPrice());
        product.setStock(request.getStock() != null ? request.getStock() : 0);
        product.setDescription(request.getDescription());
        product.setImageUrls(request.getImageUrls());
        product.setSizes(request.getSizes());
        product.setDiscountPercent(request.getDiscountPercent());
        product.setCategory(category);

        product = productRepository.save(product);
        return toResponse(product);
    }

    public ProductResponse update(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", request.getCategoryId()));

        product.setName(request.getName());
        product.setPrice(request.getPrice());
        product.setOriginalPrice(request.getOriginalPrice());
        product.setStock(request.getStock() != null ? request.getStock() : 0);
        product.setDescription(request.getDescription());
        product.setImageUrls(request.getImageUrls());
        product.setSizes(request.getSizes());
        product.setDiscountPercent(request.getDiscountPercent());
        product.setCategory(category);

        product = productRepository.save(product);
        return toResponse(product);
    }

    public void delete(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product", id);
        }
        productRepository.deleteById(id);
    }

    private PageResponse<ProductResponse> toPageResponse(Page<Product> page) {
        return PageResponse.<ProductResponse>builder()
                .content(page.getContent().stream().map(this::toResponse).toList())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }

    private ProductResponse toResponse(Product p) {
        Double rating = commentRepository.getAverageRatingByProductId(p.getId()).orElse(0.0);
        long reviewCount = commentRepository.countByProductId(p.getId());

        return ProductResponse.builder()
                .id(p.getId())
                .name(p.getName())
                .price(p.getPrice())
                .originalPrice(p.getOriginalPrice())
                .stock(p.getStock())
                .description(p.getDescription())
                .imageUrls(p.getImageUrls())
                .sizes(p.getSizes())
                .discountPercent(p.getDiscountPercent())
                .categoryId(p.getCategory() != null ? p.getCategory().getId() : null)
                .categoryName(p.getCategory() != null ? p.getCategory().getName() : null)
                .categorySlug(p.getCategory() != null ? p.getCategory().getSlug() : null)
                .rating(Math.round(rating * 10.0) / 10.0)
                .reviewCount(reviewCount)
                .inStock(p.getStock() != null && p.getStock() > 0)
                .build();
    }
}
