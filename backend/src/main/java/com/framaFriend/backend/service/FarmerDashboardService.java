package com.framaFriend.backend.service;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.framaFriend.backend.dto.FarmerDashboardResponse;
import com.framaFriend.backend.dto.LowStockItem;
import com.framaFriend.backend.dto.ProductDemand;
import com.framaFriend.backend.dto.StatusAmount;
import com.framaFriend.backend.dto.StatusCount;
import com.framaFriend.backend.dto.TopProduct;
import com.framaFriend.backend.entity.OrderStatus;
import com.framaFriend.backend.entity.PreBookingStatus;
import com.framaFriend.backend.repository.InventoryRepository;
import com.framaFriend.backend.repository.OrderItemRepository;
import com.framaFriend.backend.repository.PreBookingRepository;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class FarmerDashboardService {

     private static final int TOP_PRODUCTS_LIMIT = 5;
    // Stock at or below this many kg is reported as low
    private static final int LOW_STOCK_KG = 10;

    private final OrderItemRepository orderItemRepository;
    private final PreBookingRepository preBookingRepository;
    private final InventoryRepository inventoryRepository;

    @Transactional (readOnly = true)
    public FarmerDashboardResponse getDashboard(Long farmerId) {
        BigDecimal earned = BigDecimal.ZERO;
        BigDecimal expected = BigDecimal.ZERO;

        for (StatusAmount row : orderItemRepository.sumAmountByStatus(farmerId)) {
            if (row.status() == OrderStatus.DELIVERED) {
                earned = earned.add(row.amount());
            } else if (row.status() != OrderStatus.CANCELLED) {
                // Placed, packed or shipped: money that is on its way
                expected = expected.add(row.amount());
            }
        }

        // Every status appears in the result, even when it has 0 orders
        Map<OrderStatus, Long> ordersByStatus = new EnumMap<>(OrderStatus.class);
        for (OrderStatus status : OrderStatus.values()) {
            ordersByStatus.put(status, 0L);
        }
        for (StatusCount row : orderItemRepository.countOrdersByStatus(farmerId)) {
            ordersByStatus.put(row.status(), row.orders());
        }

        // Orders that still need the farmer to act: not yet packed or shipped
        long pendingOrders = ordersByStatus.get(OrderStatus.PLACED) + ordersByStatus.get(OrderStatus.PACKED);

        List<TopProduct> topProducts = orderItemRepository.findTopProducts(
                farmerId, OrderStatus.CANCELLED, PageRequest.of(0, TOP_PRODUCTS_LIMIT));
        List<ProductDemand> demand = preBookingRepository
                .findDemandByFarmer(farmerId, PreBookingStatus.BOOKED);
        List<LowStockItem> lowStock = inventoryRepository.findLowStock(farmerId, LOW_STOCK_KG);

        return new FarmerDashboardResponse(earned, expected, pendingOrders,
                ordersByStatus, topProducts, demand, lowStock);
    }
    
}
