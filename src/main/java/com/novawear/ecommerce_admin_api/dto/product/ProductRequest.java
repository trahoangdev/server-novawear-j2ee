package com.novawear.ecommerce_admin_api.dto.product;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ProductRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 255)
    private String name;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0", inclusive = false)
    private BigDecimal price;

    private BigDecimal originalPrice;

    @NotNull
    @Min(0)
    private Integer stock = 0;

    private String description;

    private List<String> imageUrls;

    private List<String> sizes;

    @Min(0)
    private Integer discountPercent;

    @NotNull(message = "Category ID is required")
    private Long categoryId;
}
