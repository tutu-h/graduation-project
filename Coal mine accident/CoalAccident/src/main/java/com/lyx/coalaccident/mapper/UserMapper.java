package com.lyx.coalaccident.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lyx.coalaccident.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
