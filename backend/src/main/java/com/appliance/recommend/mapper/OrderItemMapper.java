package com.appliance.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.appliance.recommend.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {
}
