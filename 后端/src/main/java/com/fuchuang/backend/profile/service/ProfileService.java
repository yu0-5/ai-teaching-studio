package com.fuchuang.backend.profile.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fuchuang.backend.auth.entity.UserEntity;
import com.fuchuang.backend.auth.mapper.UserMapper;
import com.fuchuang.backend.common.exception.BusinessException;
import com.fuchuang.backend.common.security.CurrentUserService;
import com.fuchuang.backend.profile.dto.ProfileResponse;
import com.fuchuang.backend.profile.dto.UpdateProfileRequest;
import com.fuchuang.backend.profile.entity.TeacherProfileEntity;
import com.fuchuang.backend.profile.mapper.TeacherProfileMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final CurrentUserService currentUserService;
    private final UserMapper userMapper;
    private final TeacherProfileMapper teacherProfileMapper;
    private final ProfileCompletionSupport completionSupport;

    public ProfileResponse getMyProfile() {
        UserEntity user = currentUserService.requireCurrentUser();
        TeacherProfileEntity profile = teacherProfileMapper.selectById(user.getId());
        if (profile == null) {
            profile = new TeacherProfileEntity();
            profile.setUserId(user.getId());
        }
        return toResponse(user, profile);
    }

    @Transactional
    public ProfileResponse updateMyProfile(UpdateProfileRequest request) {
        UserEntity user = currentUserService.requireCurrentUser();
        UserEntity conflictUser = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getEmail, request.email()).ne(UserEntity::getId, user.getId()).last("limit 1"));
        if (conflictUser != null) {
            throw new BusinessException(HttpStatus.CONFLICT, "该邮箱已被其他账号使用");
        }
        user.setName(request.name());
        user.setEmail(request.email());
        userMapper.updateById(user);

        TeacherProfileEntity profile = teacherProfileMapper.selectById(user.getId());
        boolean insert = profile == null;
        if (profile == null) {
            profile = new TeacherProfileEntity();
            profile.setUserId(user.getId());
        }
        profile.setRole(request.role());
        profile.setSchool(request.school());
        profile.setCity(request.city());
        profile.setPhone(request.phone());
        profile.setBio(request.bio());
        profile.setSubject(request.subject());
        profile.setGradeBand(request.gradeBand());
        profile.setTemplatePreference(request.templatePreference());
        profile.setCollaborationStyle(request.collaborationStyle());
        profile.setWeeklyGoal(request.weeklyGoal());
        if (insert) {
            teacherProfileMapper.insert(profile);
        } else {
            teacherProfileMapper.updateById(profile);
        }
        return toResponse(user, profile);
    }

    private ProfileResponse toResponse(UserEntity user, TeacherProfileEntity profile) {
        return new ProfileResponse(
            normalizeProfileText(user.getName()),
            normalizeProfileText(profile.getRole()),
            normalizeProfileText(profile.getSchool()),
            normalizeProfileText(profile.getCity()),
            user.getEmail(),
            profile.getPhone(),
            normalizeProfileText(profile.getBio()),
            normalizeProfileText(profile.getSubject()),
            normalizeProfileText(profile.getGradeBand()),
            profile.getTemplatePreference(),
            normalizeProfileText(profile.getCollaborationStyle()),
            normalizeProfileText(profile.getWeeklyGoal()),
            completionSupport.calculate(user, profile)
        );
    }

    private String normalizeProfileText(String value) {
        if (value == null) {
            return null;
        }
        return switch (value) {
            case "Demo Teacher" -> "演示教师";
            case "演示教师" -> "刘昊洋";
            case "Teacher" -> "教师";
            case "Math Teacher / Team Lead", "数学教师 / 备课组长" -> "历史教师";
            case "七至九年级" -> "八年级三班";
            case "Fuchuang Demo School", "服创演示学校" -> "海州实验中学";
            case "Shanghai" -> "上海";
            case "Prefers question-led lessons with clear structure and readable slides.", "偏好问题驱动、结构清晰、投屏可读的课堂设计。" -> "任教八年级三班历史课，偏好问题驱动、结构清晰、投屏可读的课堂设计。";
            case "Junior High Math", "初中数学" -> "初中历史";
            case "Grades 7-9" -> "七至九年级";
            case "Page-by-page co-creation" -> "逐页共创";
            case "Complete three lesson deck revisions this week and keep one reusable structure template.", "本周完成 3 套课件优化，并沉淀一组可复用的课堂结构模板。" -> "完成《虎门销烟》教案与课件大纲共创，确认内容后再生成教案和演示文件。";
            default -> value;
        };
    }
}
