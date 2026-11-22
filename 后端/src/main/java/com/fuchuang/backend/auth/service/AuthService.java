package com.fuchuang.backend.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fuchuang.backend.auth.dto.LoginRequest;
import com.fuchuang.backend.auth.dto.LoginResponse;
import com.fuchuang.backend.auth.dto.MeResponse;
import com.fuchuang.backend.auth.dto.RegisterRequest;
import com.fuchuang.backend.auth.dto.UserSummary;
import com.fuchuang.backend.auth.entity.UserEntity;
import com.fuchuang.backend.auth.mapper.UserMapper;
import com.fuchuang.backend.common.exception.BusinessException;
import com.fuchuang.backend.common.security.CurrentUserService;
import com.fuchuang.backend.common.security.DatabaseUserDetailsService;
import com.fuchuang.backend.common.security.JwtService;
import com.fuchuang.backend.profile.entity.TeacherProfileEntity;
import com.fuchuang.backend.profile.mapper.TeacherProfileMapper;
import com.fuchuang.backend.profile.service.ProfileCompletionSupport;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final DatabaseUserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final TeacherProfileMapper teacherProfileMapper;
    private final CurrentUserService currentUserService;
    private final ProfileCompletionSupport completionSupport;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        UserEntity user = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getEmail, request.email()).last("limit 1"));
        if (user == null) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "邮箱或密码错误");
        }
        user.setLastLoginAt(LocalDateTime.now());
        userMapper.updateById(user);
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtService.generateToken(user.getId(), userDetails);
        return new LoginResponse(token, new UserSummary(user.getId(), user.getName(), user.getEmail()));
    }

    @Transactional
    public LoginResponse register(RegisterRequest request) {
        UserEntity existing = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>()
            .eq(UserEntity::getEmail, request.email())
            .last("limit 1"));
        if (existing != null) {
            throw new BusinessException(HttpStatus.CONFLICT, "该邮箱已注册");
        }

        UserEntity user = new UserEntity();
        user.setName(request.name().trim());
        user.setEmail(request.email().trim());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setStatus("ACTIVE");
        user.setLastLoginAt(LocalDateTime.now());
        userMapper.insert(user);

        TeacherProfileEntity profile = new TeacherProfileEntity();
        profile.setUserId(user.getId());
        profile.setRole("教师");
        profile.setTemplatePreference("atlas");
        profile.setCollaborationStyle("逐页共创");
        teacherProfileMapper.insert(profile);

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtService.generateToken(user.getId(), userDetails);
        return new LoginResponse(token, new UserSummary(user.getId(), user.getName(), user.getEmail()));
    }

    public MeResponse me() {
        UserEntity user = currentUserService.requireCurrentUser();
        TeacherProfileEntity profile = teacherProfileMapper.selectById(user.getId());
        return new MeResponse(user.getId(), user.getName(), user.getEmail(), completionSupport.calculate(user, profile));
    }
}
