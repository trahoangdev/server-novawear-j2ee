package com.novawear.ecommerce_admin_api.controller;

import com.novawear.ecommerce_admin_api.dto.common.ApiResponse;
import com.novawear.ecommerce_admin_api.dto.common.PageResponse;
import com.novawear.ecommerce_admin_api.dto.order.CreateOrderRequest;
import com.novawear.ecommerce_admin_api.dto.order.OrderResponse;
import com.novawear.ecommerce_admin_api.service.OrderService;
import com.novawear.ecommerce_admin_api.util.AuthUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Order APIs (requires USER)")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @Operation(summary = "Create order from cart/checkout")
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        Long userId = AuthUtil.getCurrentUserId();
        OrderResponse order = orderService.createOrder(userId, request);
        return ResponseEntity.ok(ApiResponse.success("Order created", order));
    }

    @GetMapping("/my")
    @Operation(summary = "Get my orders")
    public ResponseEntity<ApiResponse<PageResponse<OrderResponse>>> getMyOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = AuthUtil.getCurrentUserId();
        PageResponse<OrderResponse> orders = orderService.getMyOrders(userId, page, size);
        return ResponseEntity.ok(ApiResponse.success(orders));
    }

    @GetMapping("/my/{id}")
    @Operation(summary = "Get my order by ID")
    public ResponseEntity<ApiResponse<OrderResponse>> getMyOrder(@PathVariable Long id) {
        Long userId = AuthUtil.getCurrentUserId();
        OrderResponse order = orderService.getMyOrderById(userId, id);
        return ResponseEntity.ok(ApiResponse.success(order));
    }
}
