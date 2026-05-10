package com.appliance.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.appliance.recommend.entity.Order;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {
}
