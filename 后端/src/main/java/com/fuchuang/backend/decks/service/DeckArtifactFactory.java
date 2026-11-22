package com.fuchuang.backend.decks.service;

import com.fuchuang.backend.common.model.studio.SlideDraftCard;
import com.fuchuang.backend.common.model.studio.SlideOutlineItem;
import com.fuchuang.backend.common.util.TimeFormats;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class DeckArtifactFactory {

    public Map<String, Object> outlineArtifact(List<SlideOutlineItem> items) {
        Map<String, Object> artifact = new LinkedHashMap<>();
        artifact.put("kind", "outline");
        artifact.put("anchorId", "outline-current");
        artifact.put("title", "课件大纲");
        artifact.put("description", "下方结构已同步到当前工作台快照。");
        artifact.put("items", items);
        return artifact;
    }

    public Map<String, Object> slidesArtifact(List<SlideDraftCard> slides) {
        Map<String, Object> artifact = new LinkedHashMap<>();
        artifact.put("kind", "slides");
        artifact.put("anchorId", "slides-current");
        artifact.put("title", "逐页内容草稿");
        artifact.put("description", "这里是当前课件最新的逐页草稿。");
        artifact.put("slides", slides);
        return artifact;
    }

    public Map<String, Object> revisionArtifact(String target, List<String> changes) {
        Map<String, Object> artifact = new LinkedHashMap<>();
        artifact.put("kind", "revision");
        artifact.put("anchorId", "revision-latest");
        artifact.put("title", "修改摘要");
        artifact.put("description", "本轮修改已合并到最新课件快照。");
        artifact.put("target", target);
        artifact.put("changes", new ArrayList<>(changes));
        return artifact;
    }

    public Map<String, Object> deliverableArtifact(String deckTitle, int slideCount, String sourceLabel) {
        return deliverableArtifact(deckTitle, slideCount, sourceLabel, null, null, null);
    }

    public Map<String, Object> deliverableArtifact(
        String deckTitle,
        int slideCount,
        String sourceLabel,
        String downloadUrl,
        String previewUrl,
        String fileName
    ) {
        return deliverableArtifact(
            "课件文件",
            "可使用当前快照导出演示文件草稿。",
            fileName == null || fileName.isBlank()
                ? (deckTitle == null || deckTitle.isBlank() ? "未命名课件" : deckTitle) + "-课件草稿.pptx"
                : fileName,
            "pptx",
            slideCount,
            sourceLabel,
            downloadUrl,
            previewUrl
        );
    }

    public Map<String, Object> deliverableArtifact(
        String title,
        String description,
        String fileName,
        String format,
        int slideCount,
        String sourceLabel,
        String downloadUrl,
        String previewUrl
    ) {
        Map<String, Object> artifact = new LinkedHashMap<>();
        artifact.put("kind", "deliverable");
        artifact.put("anchorId", anchorIdForFormat(format));
        artifact.put("title", title);
        artifact.put("description", description);
        artifact.put("fileName", fileName);
        artifact.put("format", format);
        artifact.put("slideCount", slideCount);
        artifact.put("updatedAt", TimeFormats.formatDisplay(LocalDateTime.now()) + " 生成");
        artifact.put("sourceLabel", sourceLabel);
        if (downloadUrl != null && !downloadUrl.isBlank()) {
            artifact.put("downloadUrl", downloadUrl);
        }
        if (previewUrl != null && !previewUrl.isBlank()) {
            artifact.put("previewUrl", previewUrl);
        }
        return artifact;
    }

    private String anchorIdForFormat(String format) {
        if ("docx".equals(format)) {
            return "lesson-plan-current";
        }
        if ("html".equals(format)) {
            return "interactive-game-current";
        }
        return "deliverable-current";
    }
}
