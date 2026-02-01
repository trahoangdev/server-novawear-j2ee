package com.novawear.ecommerce_admin_api.service;

import com.novawear.ecommerce_admin_api.dto.stats.StatsResponse;
import com.novawear.ecommerce_admin_api.entity.Order;
import com.novawear.ecommerce_admin_api.entity.OrderItem;
import com.novawear.ecommerce_admin_api.entity.Product;
import com.novawear.ecommerce_admin_api.repository.OrderItemRepository;
import com.novawear.ecommerce_admin_api.repository.OrderRepository;
import com.novawear.ecommerce_admin_api.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatsService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;

    public StatsResponse getStats(LocalDate from, LocalDate to) {
        LocalDateTime fromDt = from.atStartOfDay();
        LocalDateTime toDt = to.atTime(LocalTime.MAX);

        List<Order> orders = orderRepository.findByCreatedAtBetween(fromDt, toDt);

        BigDecimal totalRevenue = orders.stream()
                .map(Order::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long totalOrders = orders.size();

        List<Object[]> topProductData = orderItemRepository.findTopProductsBySales(
                fromDt, toDt, PageRequest.of(0, 10));

        List<StatsResponse.TopProductDto> topProducts = topProductData.stream()
                .map(row -> {
                    Long productId = (Long) row[0];
                    Long qty = (Long) row[1];
                    Product p = productRepository.findById(productId).orElse(null);
                    BigDecimal revenue = p != null
                            ? p.getPrice().multiply(BigDecimal.valueOf(qty))
                            : BigDecimal.ZERO;
                    return StatsResponse.TopProductDto.builder()
                            .productId(productId)
                            .productName(p != null ? p.getName() : "Unknown")
                            .quantitySold(qty)
                            .revenue(revenue)
                            .build();
                })
                .toList();

        return StatsResponse.builder()
                .totalRevenue(totalRevenue)
                .totalOrders(totalOrders)
                .topProducts(topProducts)
                .build();
    }
}
