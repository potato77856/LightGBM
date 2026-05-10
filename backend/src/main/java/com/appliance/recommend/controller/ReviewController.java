package com.appliance.recommend.controller;

import com.appliance.recommend.common.Result;
import com.appliance.recommend.entity.Review;
import com.appliance.recommend.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @GetMapping("/product/{productId}")
    public Result<List<Review>> getReviewsByProductId(@PathVariable Long productId) {
        return Result.success(reviewService.getReviewsByProductId(productId));
    }

    @GetMapping("/user/{userId}")
    public Result<List<Review>> getReviewsByUserId(@PathVariable Long userId) {
        return Result.success(reviewService.getReviewsByUserId(userId));
    }

    @PostMapping
    public Result<Review> addReview(@RequestBody Review review) {
        return Result.success(reviewService.addReview(review));
    }
}
