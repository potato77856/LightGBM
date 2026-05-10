package com.appliance.recommend.dto;

import lombok.Data;

@Data
public class UserBehaviorDTO {
    private Long productId;
    private Long categoryId;
    private String brand;
    private Integer priceRange;
    private Integer behaviorType;
    private Double behaviorWeight;
    private Integer duration;
}
