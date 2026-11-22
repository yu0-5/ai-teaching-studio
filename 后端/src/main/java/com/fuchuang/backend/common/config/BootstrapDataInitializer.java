package com.fuchuang.backend.common.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fuchuang.backend.auth.entity.UserEntity;
import com.fuchuang.backend.auth.mapper.UserMapper;
import com.fuchuang.backend.profile.entity.TeacherProfileEntity;
import com.fuchuang.backend.profile.mapper.TeacherProfileMapper;
import com.fuchuang.backend.templates.entity.TemplateEntity;
import com.fuchuang.backend.templates.mapper.TemplateMapper;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
public class BootstrapDataInitializer implements ApplicationRunner {

    private final UserMapper userMapper;
    private final TeacherProfileMapper teacherProfileMapper;
    private final TemplateMapper templateMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        refreshTemplates();

        UserEntity existing = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>()
            .eq(UserEntity::getEmail, "demo@school.edu.cn")
            .last("limit 1"));
        if (existing == null) {
            UserEntity user = new UserEntity();
            user.setEmail("demo@school.edu.cn");
            user.setName("刘昊洋");
            user.setPasswordHash(passwordEncoder.encode("demo123456"));
            user.setStatus("ACTIVE");
            user.setLastLoginAt(LocalDateTime.now());
            userMapper.insert(user);
            existing = user;
        } else if (isSeedText(existing.getName(), "Demo Teacher", "演示教师")) {
            existing.setName("刘昊洋");
            userMapper.updateById(existing);
        }

        TeacherProfileEntity profile = teacherProfileMapper.selectById(existing.getId());
        if (profile == null) {
            profile = new TeacherProfileEntity();
            profile.setUserId(existing.getId());
            applyDemoProfile(profile);
            teacherProfileMapper.insert(profile);
            return;
        }

        boolean changed = applyMissingOrSeedDemoProfile(profile);
        if (changed) {
            teacherProfileMapper.updateById(profile);
        }
    }

    private void refreshTemplates() {
        upsertTemplate(
            "ink",
            "雅墨课堂",
            "公开课",
            "低饱和米白底配深墨标题，适合正式授课与评审场景。",
            "#151515",
            "linear-gradient(135deg, #f7f1e8 0%, #dfe7f2 100%)",
            "[\"克制\",\"学术感\",\"投屏友好\"]",
            1
        );
        upsertTemplate(
            "mist",
            "晨雾实验室",
            "探究课",
            "加入清透灰绿层次，适合科学、信息技术等探索型课程。",
            "#21453d",
            "linear-gradient(135deg, #f4f7fb 0%, #e6f0ee 100%)",
            "[\"理性\",\"轻科技\",\"实验感\"]",
            2
        );
        upsertTemplate(
            "atlas",
            "星图启发",
            "培训课",
            "冷静蓝灰配信息面板，适合教师培训、校本研修与分享。",
            "#20364f",
            "linear-gradient(135deg, #f6ede1 0%, #e8dbc8 100%)",
            "[\"结构化\",\"专业\",\"信息密度高\"]",
            3
        );
        upsertTemplate(
            "amber",
            "暖杏复盘",
            "复习课",
            "浅杏与奶油白构建温和节奏，适合复习梳理和答疑课。",
            "#6c4d2d",
            "linear-gradient(135deg, #fff4e8 0%, #f2d9c2 100%)",
            "[\"亲和\",\"复盘\",\"低压力\"]",
            4
        );
    }

    private void upsertTemplate(
        String id,
        String name,
        String category,
        String description,
        String accent,
        String preview,
        String tagsJson,
        int sortOrder
    ) {
        TemplateEntity template = templateMapper.selectById(id);
        boolean insert = template == null;
        if (template == null) {
            template = new TemplateEntity();
            template.setId(id);
        }

        template.setName(name);
        template.setCategory(category);
        template.setDescription(description);
        template.setAccent(accent);
        template.setPreview(preview);
        template.setTagsJson(tagsJson);
        template.setSortOrder(sortOrder);
        template.setActive(true);

        if (insert) {
            templateMapper.insert(template);
        } else {
            templateMapper.updateById(template);
        }
    }

    private void applyDemoProfile(TeacherProfileEntity profile) {
        profile.setRole("历史教师");
        profile.setSchool("海州实验中学");
        profile.setCity("上海");
        profile.setPhone("13800001024");
        profile.setBio("任教八年级三班历史课，偏好问题驱动、结构清晰、投屏可读的课堂设计。");
        profile.setSubject("初中历史");
        profile.setGradeBand("八年级三班");
        profile.setTemplatePreference("atlas");
        profile.setCollaborationStyle("逐页共创");
        profile.setWeeklyGoal("完成《虎门销烟》教案与课件大纲共创，确认内容后再生成教案和演示文件。");
    }

    private boolean applyMissingOrSeedDemoProfile(TeacherProfileEntity profile) {
        boolean changed = false;
        if (isSeedText(profile.getRole(), "Math Teacher / Team Lead", "Teacher", "数学教师 / 备课组长")) {
            profile.setRole("历史教师");
            changed = true;
        }
        if (isSeedText(profile.getSchool(), "Fuchuang Demo School", "服创演示学校")) {
            profile.setSchool("海州实验中学");
            changed = true;
        }
        if (isSeedText(profile.getCity(), "Shanghai")) {
            profile.setCity("上海");
            changed = true;
        }
        if (isSeedText(profile.getPhone())) {
            profile.setPhone("13800001024");
            changed = true;
        }
        if (isSeedText(profile.getBio(), "Prefers question-led lessons with clear structure and readable slides.", "偏好问题驱动、结构清晰、投屏可读的课堂设计。")) {
            profile.setBio("任教八年级三班历史课，偏好问题驱动、结构清晰、投屏可读的课堂设计。");
            changed = true;
        }
        if (isSeedText(profile.getSubject(), "Junior High Math", "初中数学")) {
            profile.setSubject("初中历史");
            changed = true;
        }
        if (isSeedText(profile.getGradeBand(), "Grades 7-9", "七至九年级")) {
            profile.setGradeBand("八年级三班");
            changed = true;
        }
        if (isSeedText(profile.getTemplatePreference())) {
            profile.setTemplatePreference("atlas");
            changed = true;
        }
        if (isSeedText(profile.getCollaborationStyle(), "Page-by-page co-creation")) {
            profile.setCollaborationStyle("逐页共创");
            changed = true;
        }
        if (isSeedText(profile.getWeeklyGoal(), "Complete three lesson deck revisions this week and keep one reusable structure template.", "本周完成 3 套课件优化，并沉淀一组可复用的课堂结构模板。")) {
            profile.setWeeklyGoal("完成《虎门销烟》教案与课件大纲共创，确认内容后再生成教案和演示文件。");
            changed = true;
        }
        return changed;
    }

    private boolean isSeedText(String value, String... seedValues) {
        if (!StringUtils.hasText(value) || value.matches("\\?+")) {
            return true;
        }
        if (looksCorruptedSeedText(value)) {
            return true;
        }
        for (String seedValue : seedValues) {
            if (seedValue.equals(value)) {
                return true;
            }
        }
        return false;
    }

    private boolean looksCorruptedSeedText(String value) {
        return value.contains("�")
            || value.contains("婕旂")
            || value.contains("鏁")
            || value.contains("鍒")
            || value.contains("涓")
            || value.contains("銆")
            || value.contains("€")
            || value.contains("锛");
    }
}
