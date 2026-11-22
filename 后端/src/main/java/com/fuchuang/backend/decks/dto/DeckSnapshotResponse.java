package com.fuchuang.backend.decks.dto;

import com.fuchuang.backend.common.model.studio.ChatMessage;
import com.fuchuang.backend.common.model.studio.InsightMetric;
import com.fuchuang.backend.common.model.studio.LessonBrief;
import com.fuchuang.backend.common.model.studio.RecentDeckItem;
import com.fuchuang.backend.common.model.studio.SlideDraftCard;
import com.fuchuang.backend.common.model.studio.SlideOutlineItem;
import java.util.List;

public record DeckSnapshotResponse(
    LessonBrief lessonBrief,
    List<SlideOutlineItem> outline,
    List<SlideDraftCard> slideDrafts,
    List<ChatMessage> messages,
    List<InsightMetric> metrics,
    String activeTemplateId,
    RecentDeckItem recentDeckItem
) {
}
