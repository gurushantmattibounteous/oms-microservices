//package com.oms.order.client;
//
//import com.oms.order.dto.AnalyticsResponse;
//import com.oms.order.dto.OrderResponse;
//import org.springframework.cloud.openfeign.FeignClient;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//
//import java.util.List;
//
//@FeignClient(name = "analytics-service")
//public interface AnalyticsClient {
//
//    @GetMapping("/api/analytics")
//    AnalyticsResponse getAnalytics();
//
//    @GetMapping("/api/analytics/top")
//    List<OrderResponse> getTopOrders(@RequestParam int n);
//}


package com.oms.order.client;

import com.oms.order.dto.AnalyticsResponse;
import com.oms.order.dto.OrderResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

// 'name' must exactly match spring.application.name in analytics-service
@FeignClient(name = "analytics-service")
public interface AnalyticsClient {

    @GetMapping("/api/analytics")
    AnalyticsResponse getAnalytics();

    @GetMapping("/api/analytics/top")
    List<OrderResponse> getTopOrders(@RequestParam int n);
}
