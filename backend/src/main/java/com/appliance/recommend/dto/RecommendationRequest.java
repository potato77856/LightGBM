package com.appliance.recommend.dto;

import lombok.Data;
import java.util.List;

@Data
public class RecommendationRequest {
    private Long userId;
    private Double userLatitude;
    private Double userLongitude;
    private Integer topK;
    private List<UserBehaviorDTO> userBehaviors;
    private Boolean refresh;
}
