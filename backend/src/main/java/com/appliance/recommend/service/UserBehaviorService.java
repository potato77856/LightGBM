package com.appliance.recommend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.appliance.recommend.dto.UserBehaviorDTO;
import com.appliance.recommend.entity.Product;
import com.appliance.recommend.entity.UserBehavior;
import com.appliance.recommend.mapper.UserBehaviorMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserBehaviorService extends ServiceImpl<UserBehaviorMapper, UserBehavior> {

    public void recordBehavior(Long userId, Long productId, Integer behaviorType,
                               Product product, Integer duration,
                               BigDecimal userLat, BigDecimal userLng) {
        UserBehavior behavior = new UserBehavior();
        behavior.setUserId(userId);
        behavior.setProductId(productId);
        behavior.setCategoryId(product.getCategoryId());
        behavior.setBrand(product.getBrand());
        behavior.setPriceRange(product.getPriceRange());
        behavior.setBehaviorType(behaviorType);
        behavior.setBehaviorWeight(getBehaviorWeight(behaviorType));
        behavior.setDuration(duration);
        behavior.setUserLatitude(userLat);
        behavior.setUserLongitude(userLng);
        save(behavior);
    }

    public List<UserBehaviorDTO> getUserBehaviors(Long userId, int limit) {
        List<UserBehavior> behaviors = list(new LambdaQueryWrapper<UserBehavior>()
                .eq(UserBehavior::getUserId, userId)
                .orderByDesc(UserBehavior::getCreateTime)
                .last("LIMIT " + limit));

        return behaviors.stream().map(b -> {
            UserBehaviorDTO dto = new UserBehaviorDTO();
            BeanUtils.copyProperties(b, dto);
            return dto;
        }).collect(Collectors.toList());
    }

    private BigDecimal getBehaviorWeight(Integer behaviorType) {
        return switch (behaviorType) {
            case 1 -> BigDecimal.valueOf(1.0);
            case 2 -> BigDecimal.valueOf(2.0);
            case 3 -> BigDecimal.valueOf(3.0);
            case 4 -> BigDecimal.valueOf(10.0);
            default -> BigDecimal.valueOf(1.0);
        };
    }
}
