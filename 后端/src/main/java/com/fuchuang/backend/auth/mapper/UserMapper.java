package com.fuchuang.backend.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fuchuang.backend.auth.entity.UserEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<UserEntity> {
}
