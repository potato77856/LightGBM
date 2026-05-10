package com.appliance.recommend.controller;

import com.appliance.recommend.common.Result;
import com.appliance.recommend.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    @Autowired
    private AnalyticsService analyticsService;

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboardStats(@RequestParam(required = false) Long merchantId) {
        return Result.success(analyticsService.getDashboardStats(merchantId));
    }

    @GetMapping("/quarterly")
    public Result<Map<String, Object>> getQuarterlySales(@RequestParam(defaultValue = "2026") int year,
                                                          @RequestParam(required = false) Long merchantId) {
        return Result.success(analyticsService.getQuarterlySales(year, merchantId));
    }

    @GetMapping("/brand")
    public Result<Map<String, Object>> getSalesByBrand(@RequestParam(required = false) Long merchantId) {
        return Result.success(analyticsService.getSalesByBrand(merchantId));
    }

    @GetMapping("/category")
    public Result<Map<String, Object>> getSalesByCategory(@RequestParam(required = false) Long merchantId) {
        return Result.success(analyticsService.getSalesByCategory(merchantId));
    }
}
