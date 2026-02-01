package com.novawear.ecommerce_admin_api.service;

import com.novawear.ecommerce_admin_api.dto.cart.CartItemRequest;
import com.novawear.ecommerce_admin_api.dto.cart.CartItemResponse;
import com.novawear.ecommerce_admin_api.dto.cart.CartResponse;
import com.novawear.ecommerce_admin_api.dto.product.ProductResponse;
import com.novawear.ecommerce_admin_api.entity.CartItem;
import com.novawear.ecommerce_admin_api.entity.Product;
import com.novawear.ecommerce_admin_api.entity.User;
import com.novawear.ecommerce_admin_api.exception.ResourceNotFoundException;
import com.novawear.ecommerce_admin_api.repository.CartItemRepository;
import com.novawear.ecommerce_admin_api.repository.CommentRepository;
import com.novawear.ecommerce_admin_api.repository.ProductRepository;
import com.novawear.ecommerce_admin_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;

    public CartResponse getCart(Long userId) {
        List<CartItem> items = cartItemRepository.findByUserId(userId);
        List<CartItemResponse> responses = items.stream()
                .map(this::toCartItemResponse)
                .collect(Collectors.toList());

        int totalItems = items.stream().mapToInt(CartItem::getQuantity).sum();
        BigDecimal totalPrice = items.stream()
                .map(ci -> ci.getProduct().getPrice().multiply(BigDecimal.valueOf(ci.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return CartResponse.builder()
                .items(responses)
                .totalItems(totalItems)
                .totalPrice(totalPrice)
                .build();
    }

    public CartResponse addItem(Long userId, CartItemRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product", request.getProductId()));

        String size = request.getSelectedSize();
        cartItemRepository.findByUserIdAndProductIdAndSelectedSize(userId, request.getProductId(), size)
                .ifPresentOrElse(
                        item -> {
                            item.setQuantity(item.getQuantity() + request.getQuantity());
                            cartItemRepository.save(item);
                        },
                        () -> {
                            CartItem item = new CartItem();
                            item.setUser(user);
                            item.setProduct(product);
                            item.setQuantity(request.getQuantity());
                            item.setSelectedSize(size);
                            cartItemRepository.save(item);
                        }
                );

        return getCart(userId);
    }

    public CartResponse updateItem(Long userId, Long itemId, Integer quantity) {
        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item", itemId));
        if (!item.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Cart item", itemId);
        }
        if (quantity < 1) {
            cartItemRepository.delete(item);
        } else {
            item.setQuantity(quantity);
            cartItemRepository.save(item);
        }
        return getCart(userId);
    }

    public void removeItem(Long userId, Long itemId) {
        cartItemRepository.findById(itemId).ifPresent(item -> {
            if (item.getUser().getId().equals(userId)) {
                cartItemRepository.delete(item);
            }
        });
    }

    public void clearCart(Long userId) {
        cartItemRepository.deleteByUserId(userId);
    }

    private CartItemResponse toCartItemResponse(CartItem ci) {
        Product p = ci.getProduct();
        ProductResponse pr = ProductResponse.builder()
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
                .rating(commentRepository.getAverageRatingByProductId(p.getId()).orElse(0.0))
                .reviewCount(commentRepository.countByProductId(p.getId()))
                .inStock(p.getStock() != null && p.getStock() > 0)
                .build();

        BigDecimal subtotal = p.getPrice().multiply(BigDecimal.valueOf(ci.getQuantity()));
        return CartItemResponse.builder()
                .id(ci.getId())
                .product(pr)
                .quantity(ci.getQuantity())
                .selectedSize(ci.getSelectedSize())
                .subtotal(subtotal)
                .build();
    }
}
