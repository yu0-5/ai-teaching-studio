package com.fuchuang.backend.common.model.studio;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecentDeckItem {
    private String id;
    private String title;
    private String subject;
    private String status;
    private String updatedAt;
    private String slides;
    private String focus;
}
