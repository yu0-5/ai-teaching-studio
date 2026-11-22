package com.fuchuang.backend.common.model.studio;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComposerAttachment {
    private String id;
    private String name;
    private String sizeLabel;
    private String mimeType;
    private String kind;
    private String previewUrl;
}
