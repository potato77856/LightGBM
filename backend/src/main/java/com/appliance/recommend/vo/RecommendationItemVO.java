package com.appliance.recommend.vo;

import lombok.Data;

@Data
public class RecommendationItemVO {
    private Long productId;
    private Integer rank;
    private Double score;
    private String reason;
}
