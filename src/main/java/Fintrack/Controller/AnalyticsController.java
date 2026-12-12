
package Fintrack.controller;

import Fintrack.service.AnalyticsService;

import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@CrossOrigin(origins = "*")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/monthly")
    public Map<String, Object> getMonthlyAnalytics(
            @RequestParam Long userId,
            @RequestParam String month) {

        return analyticsService.getMonthlyAnalytics(userId, month);
    }

    @GetMapping("/categories")
public List<Map<String, Object>> getCategoryAnalytics(
        @RequestParam Long userId,
        @RequestParam String month) {

    return analyticsService.getCategoryAnalytics(userId, month);
}
}
