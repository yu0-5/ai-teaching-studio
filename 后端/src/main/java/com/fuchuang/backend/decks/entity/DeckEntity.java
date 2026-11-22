package com.fuchuang.backend.decks.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fuchuang.backend.common.persistence.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("decks")
@EqualsAndHashCode(callSuper = true)
public class DeckEntity extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String title;
    private String subject;
    private String status;
    private String focus;
    private String templateId;
    private String lastRevisionLabel;
    private String lessonBriefJson;
    private String outlineJson;
    private String slideDraftsJson;
    private String metricsJson;
    private Integer exportCount;
    private LocalDateTime lastExportedAt;
}
