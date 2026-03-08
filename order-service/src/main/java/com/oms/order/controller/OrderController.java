package com.oms.order.controller;

import com.oms.order.client.AnalyticsClient;
import com.oms.order.config.OrderLogger;
import com.oms.order.service.OrderService;
//import com.oms.auth.dto.AnalyticsResponse;
import com.oms.order.dto.AnalyticsResponse;  // CORRECT - from order-service's own dto
import com.oms.order.dto.CreateOrderRequest;
import com.oms.order.dto.OrderResponse;
import com.oms.order.model.OrderStatus;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final AnalyticsClient analyticsClient;
    private final OrderLogger orderLogger;

    public OrderController(OrderService orderService,
                           AnalyticsClient analyticsClient,
                           OrderLogger orderLogger) {
        this.orderService = orderService;
        this.analyticsClient = analyticsClient;
        this.orderLogger = orderLogger;
    }

    // Only ADMIN and TRADER can place orders
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TRADER')")
    public ResponseEntity<OrderResponse> placeOrder(@RequestBody CreateOrderRequest request) {
        OrderResponse response = orderService.placeOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // All roles can view orders
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TRADER', 'VIEWER')")
    public ResponseEntity<List<OrderResponse>> getAllOrders(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) String customerId) {

        if (status != null) {
            return ResponseEntity.ok(orderService.getOrdersByStatus(status));
        }

        if (customerId != null) {
            return ResponseEntity.ok(orderService.getOrdersByCustomer(customerId));
        }

        return ResponseEntity.ok(orderService.getAllOrders());
    }

    // All roles can view a single order
    @GetMapping("/{orderId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRADER', 'VIEWER')")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable String orderId) {
        return ResponseEntity.ok(orderService.getOrder(orderId));
    }

    // Only ADMIN and TRADER can cancel orders
    @PutMapping("/{orderId}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRADER')")
    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable String orderId) {
        return ResponseEntity.ok(orderService.cancelOrder(orderId));
    }

    // Analytics fetched from analytics-service via Feign
    @GetMapping("/analytics")
    @PreAuthorize("hasAnyRole('ADMIN', 'VIEWER')")
    public ResponseEntity<AnalyticsResponse> getAnalytics() {
        return ResponseEntity.ok(analyticsClient.getAnalytics());
    }

    @GetMapping("/analytics/top")
    @PreAuthorize("hasAnyRole('ADMIN', 'VIEWER')")
    public ResponseEntity<List<OrderResponse>> getTopOrders(
            @RequestParam(defaultValue = "5") int n) {
        return ResponseEntity.ok(analyticsClient.getTopOrders(n));
    }

    // Only ADMIN can view logs
    @GetMapping("/logs")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getLogs() {
        return ResponseEntity.ok(Map.of(
                "totalEntries", orderLogger.countLogEntries(),
                "log", orderLogger.readAllLogs()
        ));
    }
}