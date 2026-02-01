package com.novawear.ecommerce_admin_api.dto.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class CreateOrderRequest {

    @NotEmpty(message = "Order items are required")
    @Valid
    private List<OrderItemRequest> items;

    @NotNull(message = "Shipping info is required")
    @Valid
    private ShippingInfoRequest shippingInfo;

    private String note;

    @Data
    public static class OrderItemRequest {
        @NotNull
        private Long productId;
        @NotNull
        @jakarta.validation.constraints.Min(1)
        private Integer quantity;
        private String selectedSize;
    }

    @Data
    public static class ShippingInfoRequest {
        @NotNull(message = "Full name is required")
        private String fullName;
        @NotNull(message = "Phone is required")
        private String phone;
        private String email;
        @NotNull(message = "Address is required")
        private String address;
        private String city;
        private String district;
    }
}
