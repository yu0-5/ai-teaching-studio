package com.fuchuang.backend.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fuchuang.backend.common.persistence.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("users")
@EqualsAndHashCode(callSuper = true)
public class UserEntity extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String email;
    private String name;
    private String passwordHash;
    private String status;
    private LocalDateTime lastLoginAt;
}
