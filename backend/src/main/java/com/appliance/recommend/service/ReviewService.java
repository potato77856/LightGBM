package com.appliance.recommend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.appliance.recommend.entity.Review;
import com.appliance.recommend.mapper.ReviewMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewService extends ServiceImpl<ReviewMapper, Review> {

    public List<Review> getReviewsByProductId(Long productId) {
        return list(new LambdaQueryWrapper<Review>()
                .eq(Review::getProductId, productId)
                .orderByDesc(Review::getCreateTime));
    }

    public List<Review> getReviewsByUserId(Long userId) {
        return list(new LambdaQueryWrapper<Review>()
                .eq(Review::getUserId, userId)
                .orderByDesc(Review::getCreateTime));
    }

    public Review addReview(Review review) {
        save(review);
        return review;
    }
}
