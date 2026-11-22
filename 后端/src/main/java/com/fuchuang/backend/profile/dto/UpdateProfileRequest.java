package com.fuchuang.backend.profile.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UpdateProfileRequest(
    @NotBlank(message = "请填写姓名")
    String name,
    String role,
    String school,
    String city,
    @Email(message = "邮箱格式不正确")
    @NotBlank(message = "请填写邮箱")
    String email,
    String phone,
    String bio,
    String subject,
    String gradeBand,
    String templatePreference,
    String collaborationStyle,
    String weeklyGoal
) {
}
