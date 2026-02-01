package com.novawear.ecommerce_admin_api.dto.stats;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class StatsResponse {

    private BigDecimal totalRevenue;
    private Long totalOrders;
    private List<TopProductDto> topProducts;

    @Data
    @Builder
    public static class TopProductDto {
        private Long productId;
        private String productName;
        private Long quantitySold;
        private BigDecimal revenue;
    }
}
