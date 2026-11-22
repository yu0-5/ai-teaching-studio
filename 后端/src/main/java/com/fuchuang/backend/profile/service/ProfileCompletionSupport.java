package com.fuchuang.backend.profile.service;

import com.fuchuang.backend.auth.entity.UserEntity;
import com.fuchuang.backend.profile.entity.TeacherProfileEntity;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ProfileCompletionSupport {

    public int calculate(UserEntity user, TeacherProfileEntity profile) {
        List<String> checklist = List.of(
            safe(user == null ? null : user.getName()),
            safe(profile == null ? null : profile.getRole()),
            safe(profile == null ? null : profile.getSchool()),
            safe(profile == null ? null : profile.getCity()),
            safe(user == null ? null : user.getEmail()),
            safe(profile == null ? null : profile.getPhone()),
            safe(profile == null ? null : profile.getBio()),
            safe(profile == null ? null : profile.getSubject()),
            safe(profile == null ? null : profile.getGradeBand()),
            safe(profile == null ? null : profile.getTemplatePreference()),
            safe(profile == null ? null : profile.getCollaborationStyle()),
            safe(profile == null ? null : profile.getWeeklyGoal())
        );
        long completed = checklist.stream().filter(item -> !item.isBlank()).count();
        return (int) Math.round(completed * 100.0 / checklist.size());
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }
}
