package com.appliance.recommend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("logistics")
public class Logistics {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private String trackingNumber;
    private String company;
    private Integer status;
    private String currentLocation;
    private String detail;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
