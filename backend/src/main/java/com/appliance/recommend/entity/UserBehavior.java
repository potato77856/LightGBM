package com.appliance.recommend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("user_behavior")
public class UserBehavior {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long productId;
    private Long categoryId;
    private String brand;
    private Integer priceRange;
    private Integer behaviorType;
    private BigDecimal behaviorWeight;
    private Integer duration;
    private BigDecimal userLatitude;
    private BigDecimal userLongitude;
    private LocalDateTime createTime;
}
