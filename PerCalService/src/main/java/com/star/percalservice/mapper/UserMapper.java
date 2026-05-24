package com.star.percalservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.star.percalservice.model.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper  
public interface UserMapper extends BaseMapper<User> {
}  