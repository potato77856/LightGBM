package com.appliance.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.appliance.recommend.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
