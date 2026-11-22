package com.fuchuang.backend.common.model.studio;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage {
    private Long id;
    private String role;
    private String text;
    private String meta;
    private String status;
    private List<Map<String, Object>> artifacts = new ArrayList<>();
    private List<ComposerAttachment> attachments = new ArrayList<>();
}
