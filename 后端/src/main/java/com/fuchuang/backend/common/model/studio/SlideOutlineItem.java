package com.fuchuang.backend.common.model.studio;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SlideOutlineItem {
    private Integer id;
    private String title;
    private String summary;
    private String duration;
    private String tone;
}
