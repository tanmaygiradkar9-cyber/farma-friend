package com.framaFriend.backend.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import com.framaFriend.backend.entity.OrderStatus;

public record FarmerDashboardResponse(
    BigDecimal earned,
        BigDecimal expected,
        long pendingOrders,
        Map<OrderStatus, Long> ordersByStatus,
        List<TopProduct> topProducts,
        List<ProductDemand> preBookingDemand,
        List<LowStockItem> lowStock
) {
    
}
