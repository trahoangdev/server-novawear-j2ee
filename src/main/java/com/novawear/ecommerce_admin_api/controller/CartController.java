package com.novawear.ecommerce_admin_api.controller;

import com.novawear.ecommerce_admin_api.dto.cart.CartItemRequest;
import com.novawear.ecommerce_admin_api.dto.cart.CartResponse;
import com.novawear.ecommerce_admin_api.dto.common.ApiResponse;
import com.novawear.ecommerce_admin_api.service.CartService;
import com.novawear.ecommerce_admin_api.util.AuthUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@Tag(name = "Cart", description = "Cart APIs (requires USER)")
public class CartController {

    private final CartService cartService;

    @GetMapping
    @Operation(summary = "Get cart")
    public ResponseEntity<ApiResponse<CartResponse>> getCart() {
        Long userId = AuthUtil.getCurrentUserId();
        CartResponse cart = cartService.getCart(userId);
        return ResponseEntity.ok(ApiResponse.success(cart));
    }

    @PostMapping("/add")
    @Operation(summary = "Add item to cart")
    public ResponseEntity<ApiResponse<CartResponse>> addItem(@Valid @RequestBody CartItemRequest request) {
        Long userId = AuthUtil.getCurrentUserId();
        CartResponse cart = cartService.addItem(userId, request);
        return ResponseEntity.ok(ApiResponse.success(cart));
    }

    @PutMapping("/{itemId}")
    @Operation(summary = "Update cart item quantity")
    public ResponseEntity<ApiResponse<CartResponse>> updateItem(@PathVariable Long itemId,
                                                                @RequestParam int quantity) {
        Long userId = AuthUtil.getCurrentUserId();
        CartResponse cart = cartService.updateItem(userId, itemId, quantity);
        return ResponseEntity.ok(ApiResponse.success(cart));
    }

    @DeleteMapping("/{itemId}")
    @Operation(summary = "Remove item from cart")
    public ResponseEntity<ApiResponse<Void>> removeItem(@PathVariable Long itemId) {
        Long userId = AuthUtil.getCurrentUserId();
        cartService.removeItem(userId, itemId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @DeleteMapping
    @Operation(summary = "Clear cart")
    public ResponseEntity<ApiResponse<Void>> clearCart() {
        Long userId = AuthUtil.getCurrentUserId();
        cartService.clearCart(userId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
