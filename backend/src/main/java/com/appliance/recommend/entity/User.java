package com.appliance.recommend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    private String password;
    private String nickname;
    private String phone;
    private String email;
    private String avatar;
    private String address;
    private String receiverName;
    private String receiverPhone;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Integer age;
    private Integer gender;
    private Integer consumptionLevel;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
