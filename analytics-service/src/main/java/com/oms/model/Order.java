package com.oms.analytics.model;

//package com.oms.analytics.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    private String orderId;
    private String customerId;
    private String symbol;
    private OrderType type;
    private double quantity;
    private double price;
    private OrderStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String notes;

    public static Order create(String customerId, String symbol,
                               OrderType type, double quantity, double price) {
        return Order.builder()
                .orderId(UUID.randomUUID().toString())
                .customerId(customerId)
                .symbol(symbol)
                .type(type)
                .quantity(quantity)
                .price(price)
                .status(OrderStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    public double getTotalValue() {
        return quantity * price;
    }
}