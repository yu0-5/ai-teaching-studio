package com.fuchuang.backend.decks.dto;

import com.fuchuang.backend.common.model.studio.RequirementItem;
import com.fuchuang.backend.common.model.studio.SelectedBlock;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record SendMessageRequest(
    @NotBlank(message = "Prompt is required")
    String prompt,
    String displayText,
    List<SelectedBlock> selectedBlocks,
    List<String> attachmentIds,
    List<RequirementItem> requirements
) {
}
