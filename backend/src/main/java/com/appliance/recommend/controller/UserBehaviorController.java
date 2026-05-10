package com.appliance.recommend.controller;

import com.appliance.recommend.common.Result;
import com.appliance.recommend.entity.Product;
import com.appliance.recommend.service.ProductService;
import com.appliance.recommend.service.UserBehaviorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/behavior")
public class UserBehaviorController {

    @Autowired
    private UserBehaviorService userBehaviorService;

    @Autowired
    private ProductService productService;

    @PostMapping("/record")
    public Result<Boolean> recordBehavior(@RequestBody Map<String, Object> params) {
        try {
            Long userId = Long.valueOf(params.get("userId").toString());
            Long productId = Long.valueOf(params.get("productId").toString());
            Integer behaviorType = Integer.valueOf(params.get("behaviorType").toString());
            Integer duration = params.get("duration") != null ? Integer.valueOf(params.get("duration").toString()) : 0;
            BigDecimal userLat = params.get("userLatitude") != null ? new BigDecimal(params.get("userLatitude").toString()) : null;
            BigDecimal userLng = params.get("userLongitude") != null ? new BigDecimal(params.get("userLongitude").toString()) : null;

            Product product = productService.getProductById(productId);
            if (product == null) {
                return Result.error("商品不存在");
            }

            userBehaviorService.recordBehavior(userId, productId, behaviorType, product, duration, userLat, userLng);
            return Result.success(true);
        } catch (Exception e) {
            return Result.error("记录行为失败: " + e.getMessage());
        }
    }
}
