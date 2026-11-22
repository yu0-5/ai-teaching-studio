package com.fuchuang.backend.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
    @NotBlank(message = "请填写姓名")
    String name,
    @Email(message = "邮箱格式不正确")
    @NotBlank(message = "请填写邮箱")
    String email,
    @NotBlank(message = "请填写密码")
    @Size(min = 8, message = "密码至少需要 8 位")
    String password,
    String emailCode
) {
}
