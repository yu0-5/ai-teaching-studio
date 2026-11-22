package com.fuchuang.backend.common.model.studio;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SelectedBlock {
    private String id;
    private String anchorId;
    private String label;
    private String text;
    private String instruction;
    private Boolean instructionConfirmed;
    private String kind;
    private Integer slideId;
    private Integer itemIndex;
}
