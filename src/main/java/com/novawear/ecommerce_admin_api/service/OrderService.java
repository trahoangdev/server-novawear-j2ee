package com.novawear.ecommerce_admin_api.service;

import com.novawear.ecommerce_admin_api.dto.common.PageResponse;
import com.novawear.ecommerce_admin_api.dto.order.CreateOrderRequest;
import com.novawear.ecommerce_admin_api.dto.order.OrderResponse;
import com.novawear.ecommerce_admin_api.entity.*;
import com.novawear.ecommerce_admin_api.exception.ResourceNotFoundException;
import com.novawear.ecommerce_admin_api.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CartItemRepository cartItemRepository;

    @Transactional
    public OrderResponse createOrder(Long userId, CreateOrderRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        Order order = new Order();
        order.setUser(user);
        order.setStatus(Order.OrderStatus.PENDING);
        order.setShippingFullName(request.getShippingInfo().getFullName());
        order.setShippingPhone(request.getShippingInfo().getPhone());
        order.setShippingEmail(request.getShippingInfo().getEmail());
        order.setShippingAddress(buildAddress(request.getShippingInfo()));
        order.setNote(request.getNote());

        BigDecimal total = BigDecimal.ZERO;
        List<OrderItem> items = new ArrayList<>();

        for (CreateOrderRequest.OrderItemRequest itemReq : request.getItems()) {
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product", itemReq.getProductId()));

            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setProduct(product);
            oi.setQuantity(itemReq.getQuantity());
            oi.setPrice(product.getPrice());
            oi.setSelectedSize(itemReq.getSelectedSize());
            items.add(oi);

            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity())));
        }

        order.setTotalPrice(total);
        order.setItems(items);
        order = orderRepository.save(order);

        return toResponse(order);
    }

    public PageResponse<OrderResponse> getMyOrders(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Order> orders = orderRepository.findByUserId(userId, pageable);
        return toPageResponse(orders);
    }

    public OrderResponse getMyOrderById(Long userId, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
        if (!order.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Order", orderId);
        }
        return toResponse(order);
    }

    @Transactional
    public void updateOrderStatus(Long orderId, Order.OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
        order.setStatus(status);
        orderRepository.save(order);
    }

    public PageResponse<OrderResponse> getAllOrders(Order.OrderStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Order> orders = status != null
                ? orderRepository.findAllByStatus(status, pageable)
                : orderRepository.findAll(pageable);
        return toPageResponse(orders);
    }

    private String buildAddress(CreateOrderRequest.ShippingInfoRequest info) {
        StringBuilder sb = new StringBuilder();
        if (info.getAddress() != null) sb.append(info.getAddress());
        if (info.getDistrict() != null && !info.getDistrict().isBlank()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(info.getDistrict());
        }
        if (info.getCity() != null && !info.getCity().isBlank()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(info.getCity());
        }
        return sb.toString();
    }

    private PageResponse<OrderResponse> toPageResponse(Page<Order> page) {
        return PageResponse.<OrderResponse>builder()
                .content(page.getContent().stream().map(this::toResponse).toList())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }

    private OrderResponse toResponse(Order o) {
        List<OrderResponse.OrderItemResponse> itemResponses = o.getItems().stream()
                .map(oi -> OrderResponse.OrderItemResponse.builder()
                        .productId(oi.getProduct().getId())
                        .productName(oi.getProduct().getName())
                        .productImage(oi.getProduct().getImageUrls() != null && !oi.getProduct().getImageUrls().isEmpty()
                                ? oi.getProduct().getImageUrls().get(0) : null)
                        .quantity(oi.getQuantity())
                        .price(oi.getPrice())
                        .selectedSize(oi.getSelectedSize())
                        .build())
                .toList();

        return OrderResponse.builder()
                .id(o.getId())
                .orderNumber("ORD-" + o.getId())
                .totalPrice(o.getTotalPrice())
                .status(o.getStatus().name())
                .shippingAddress(o.getShippingAddress())
                .shippingFullName(o.getShippingFullName())
                .shippingPhone(o.getShippingPhone())
                .createdAt(o.getCreatedAt())
                .items(itemResponses)
                .build();
    }
}
