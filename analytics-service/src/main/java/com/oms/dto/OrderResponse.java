//package com.oms.analytics.dto;

package com.oms.analytics.dto;

import com.oms.analytics.model.Order;
import com.oms.analytics.model.OrderStatus;
import com.oms.analytics.model.OrderType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class OrderResponse {
    private String orderId;
    private String customerId;
    private String symbol;
    private OrderType type;
    private double quantity;
    private double price;
    private double totalValue;
    private OrderStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String notes;

    public static OrderResponse from(Order order) {
        return OrderResponse.builder()
                .orderId(order.getOrderId())
                .customerId(order.getCustomerId())
                .symbol(order.getSymbol())
                .type(order.getType())
                .quantity(order.getQuantity())
                .price(order.getPrice())
                .totalValue(order.getTotalValue())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .notes(order.getNotes())
                .build();
    }
}