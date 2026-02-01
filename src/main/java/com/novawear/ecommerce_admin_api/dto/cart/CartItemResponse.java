package com.novawear.ecommerce_admin_api.dto.cart;

import com.novawear.ecommerce_admin_api.dto.product.ProductResponse;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class CartItemResponse {

    private Long id;
    private ProductResponse product;
    private Integer quantity;
    private String selectedSize;
    private BigDecimal subtotal;
}
