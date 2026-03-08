package com.oms.analytics.dto;

//package com.oms.analytics.dto;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class AnalyticsResponse {
    private double totalOrderAmount;
    private double totalBuyAmount;
    private double totalSellAmount;
    private String topCustomerByVolume;
    private double topCustomerVolume;
    private Map<String, Long> ordersByStatus;
    private long totalOrderCount;
}