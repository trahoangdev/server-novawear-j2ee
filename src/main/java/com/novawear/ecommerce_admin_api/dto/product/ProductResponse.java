package com.novawear.ecommerce_admin_api.dto.product;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class ProductResponse {

    private Long id;
    private String name;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Integer stock;
    private String description;
    private List<String> imageUrls;
    private List<String> sizes;
    private Integer discountPercent;
    private Long categoryId;
    private String categoryName;
    private String categorySlug;
    private Double rating;
    private Long reviewCount;
    private Boolean inStock;
}
