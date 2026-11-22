package com.fuchuang.backend.ai.service;

import com.fuchuang.backend.common.model.studio.InsightMetric;
import com.fuchuang.backend.common.model.studio.LessonBrief;
import com.fuchuang.backend.common.model.studio.SlideDraftCard;
import com.fuchuang.backend.common.model.studio.SlideOutlineItem;
import java.util.List;
import lombok.Data;

@Data
public class AiGeneratedPayload {
    private String assistantReply;
    private String meta;
    private String status;
    private String focus;
    private String lastRevisionLabel;
    private Boolean finalResult;
    private String deliverableDownloadUrl;
    private String deliverablePreviewUrl;
    private String deliverableFileName;
    private String lessonPlanDownloadUrl;
    private String lessonPlanPreviewUrl;
    private String lessonPlanFileName;
    private String interactiveGameDownloadUrl;
    private String interactiveGamePreviewUrl;
    private String interactiveGameFileName;
    private LessonBrief lessonBrief;
    private List<SlideOutlineItem> outline;
    private List<SlideDraftCard> slideDrafts;
    private List<InsightMetric> metrics;
}
