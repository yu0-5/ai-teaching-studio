package com.fuchuang.backend.profile.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fuchuang.backend.common.persistence.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("teacher_profiles")
@EqualsAndHashCode(callSuper = true)
public class TeacherProfileEntity extends BaseEntity {

    @TableId(type = IdType.INPUT)
    private Long userId;
    private String role;
    private String school;
    private String city;
    private String phone;
    private String bio;
    private String subject;
    private String gradeBand;
    private String templatePreference;
    private String collaborationStyle;
    private String weeklyGoal;
}
