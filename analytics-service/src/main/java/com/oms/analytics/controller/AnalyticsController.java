//package com.oms.analytics.controller;
//package com.oms.analytics.controller;
package com.oms.analytics.controller;
import com.oms.analytics.dto.AnalyticsResponse;
import com.oms.analytics.dto.OrderResponse;
import com.oms.analytics.service.AnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'VIEWER')")
    public ResponseEntity<AnalyticsResponse> getAnalytics() {
        return ResponseEntity.ok(analyticsService.computeAnalytics());
    }

    @GetMapping("/top")
    @PreAuthorize("hasAnyRole('ADMIN', 'VIEWER')")
    public ResponseEntity<List<OrderResponse>> getTopOrders(
            @RequestParam(defaultValue = "5") int n) {
        return ResponseEntity.ok(
                analyticsService.getTopOrdersByValue(n).stream()
                        .map(OrderResponse::from)
                        .toList());
    }
}