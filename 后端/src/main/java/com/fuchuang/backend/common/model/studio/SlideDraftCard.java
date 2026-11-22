package com.fuchuang.backend.common.model.studio;

import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SlideDraftCard {
    private Integer id;
    private String title;
    private String objective;
    private List<String> bullets = new ArrayList<>();
    private String narration;
    private String visual;
}
