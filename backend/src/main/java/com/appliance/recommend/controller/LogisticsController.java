package com.appliance.recommend.controller;

import com.appliance.recommend.common.Result;
import com.appliance.recommend.entity.Logistics;
import com.appliance.recommend.service.LogisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/logistics")
public class LogisticsController {

    @Autowired
    private LogisticsService logisticsService;

    @GetMapping("/order/{orderId}")
    public Result<Logistics> getLogisticsByOrderId(@PathVariable Long orderId) {
        return Result.success(logisticsService.getLogisticsByOrderId(orderId));
    }

    @PostMapping
    public Result<Logistics> createLogistics(@RequestBody Logistics logistics) {
        return Result.success(logisticsService.createLogistics(logistics));
    }

    @PutMapping("/{id}")
    public Result<Boolean> updateLogistics(@PathVariable Long id, @RequestBody Logistics logistics) {
        logistics.setId(id);
        return Result.success(logisticsService.updateLogistics(logistics));
    }
}
