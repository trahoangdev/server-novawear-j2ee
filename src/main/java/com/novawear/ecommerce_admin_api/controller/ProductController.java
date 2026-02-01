package com.novawear.ecommerce_admin_api.controller;

import com.novawear.ecommerce_admin_api.dto.common.ApiResponse;
import com.novawear.ecommerce_admin_api.dto.common.PageResponse;
import com.novawear.ecommerce_admin_api.dto.product.ProductResponse;
import com.novawear.ecommerce_admin_api.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Public product APIs")
public class ProductController {

    private final ProductService productService;

    @GetMapping
    @Operation(summary = "Search products (public)")
    public ResponseEntity<ApiResponse<PageResponse<ProductResponse>>> search(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false, defaultValue = "false") boolean discount,
            @RequestParam(required = false, defaultValue = "newest") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        PageResponse<ProductResponse> result = productService.searchProducts(
                categoryId, search, minPrice, maxPrice, discount, sort, page, size);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID (public)")
    public ResponseEntity<ApiResponse<ProductResponse>> getById(@PathVariable Long id) {
        ProductResponse product = productService.getById(id);
        return ResponseEntity.ok(ApiResponse.success(product));
    }
}
