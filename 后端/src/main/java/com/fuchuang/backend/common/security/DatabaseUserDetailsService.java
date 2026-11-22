package com.fuchuang.backend.common.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fuchuang.backend.auth.entity.UserEntity;
import com.fuchuang.backend.auth.mapper.UserMapper;
import com.fuchuang.backend.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DatabaseUserDetailsService implements UserDetailsService {

    private final UserMapper userMapper;

    @Override
    public UserDetails loadUserByUsername(String username) {
        UserEntity user = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getEmail, username).last("limit 1"));
        if (user == null || !"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "邮箱或密码错误");
        }
        return User.withUsername(user.getEmail()).password(user.getPasswordHash()).authorities("ROLE_TEACHER").build();
    }
}
