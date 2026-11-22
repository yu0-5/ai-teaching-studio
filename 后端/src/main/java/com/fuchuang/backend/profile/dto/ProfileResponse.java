package com.fuchuang.backend.profile.dto;

public record ProfileResponse(
    String name,
    String role,
    String school,
    String city,
    String email,
    String phone,
    String bio,
    String subject,
    String gradeBand,
    String templatePreference,
    String collaborationStyle,
    String weeklyGoal,
    Integer profileCompletion
) {
}
