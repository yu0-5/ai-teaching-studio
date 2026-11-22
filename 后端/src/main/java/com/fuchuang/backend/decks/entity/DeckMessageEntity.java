package com.fuchuang.backend.decks.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fuchuang.backend.common.persistence.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("deck_messages")
@EqualsAndHashCode(callSuper = true)
public class DeckMessageEntity extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long deckId;
    private Long userId;
    private String role;
    private String text;
    private String meta;
    private String attachmentsJson;
    private String artifactsJson;
}
