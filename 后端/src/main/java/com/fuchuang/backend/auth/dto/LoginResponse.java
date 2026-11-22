package com.fuchuang.backend.auth.dto;

public record LoginResponse(String token, UserSummary user) {
}
