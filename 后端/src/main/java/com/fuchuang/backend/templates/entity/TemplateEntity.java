package com.fuchuang.backend.templates.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fuchuang.backend.common.persistence.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("template_catalog")
@EqualsAndHashCode(callSuper = true)
public class TemplateEntity extends BaseEntity {

    @TableId(type = IdType.INPUT)
    private String id;
    private String name;
    private String category;
    private String description;
    private String accent;
    private String preview;
    private String tagsJson;
    private Integer sortOrder;
    private Boolean active;
}
