package com.fuchuang.backend.common.model.studio;

import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LessonBrief {
    private String title;
    private String subject;
    private String grade;
    private String duration;
    private String scenario;
    private List<String> goals = new ArrayList<>();
    private String notes;
}
