package com.appliance.recommend.controller;

import com.appliance.recommend.common.Result;
import com.appliance.recommend.service.RecommendationService;
import com.appliance.recommend.vo.RecommendationItemVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommend")
public class RecommendationController {

    @Autowired
    private RecommendationService recommendationService;

    @GetMapping("/{userId}")
    public Result<List<RecommendationItemVO>> getRecommendations(
            @PathVariable Long userId,
            @RequestParam(required = false) Double userLatitude,
            @RequestParam(required = false) Double userLongitude,
            @RequestParam(required = false, defaultValue = "10") Integer topK,
            @RequestParam(required = false, defaultValue = "false") Boolean refresh) {
        List<RecommendationItemVO> recommendations = recommendationService.getRecommendations(
                userId, userLatitude, userLongitude, topK, refresh);
        return Result.success(recommendations);
    }
}
