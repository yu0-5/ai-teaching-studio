package com.fuchuang.backend.files.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fuchuang.backend.common.persistence.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("uploaded_files")
@EqualsAndHashCode(callSuper = true)
public class UploadedFileEntity extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String originalName;
    private String storagePath;
    private String mimeType;
    private Long sizeBytes;
    private String kind;
    private String extractedText;
}
