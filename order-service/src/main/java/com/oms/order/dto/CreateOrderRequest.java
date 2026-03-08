package com.oms.order.dto;

import com.oms.order.model.OrderType;
import lombok.Data;

@Data
public class CreateOrderRequest {
    private String customerId;
    private String symbol;
    private OrderType type;
    private double quantity;
    private double price;
}