package com.fuchuang.backend.common.util;

import com.fuchuang.backend.common.model.studio.InsightMetric;
import com.fuchuang.backend.common.model.studio.LessonBrief;
import com.fuchuang.backend.common.model.studio.SlideDraftCard;
import com.fuchuang.backend.common.model.studio.SlideOutlineItem;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.springframework.util.StringUtils;

public final class DisplayTextLocalizer {

    private static final Map<String, String> EXACT_REPLACEMENTS = Map.ofEntries(
        Map.entry("Deck Outline", "课件大纲"),
        Map.entry("The structure below is synced to the current workspace snapshot.", "下方结构已同步到当前工作台快照。"),
        Map.entry("Slide Drafts", "逐页内容草稿"),
        Map.entry("These are the latest slide-level drafts for the current deck.", "这里是当前课件最新的逐页草稿。"),
        Map.entry("Revision Summary", "修改摘要"),
        Map.entry("This revision is already merged into the latest deck snapshot.", "本轮修改已合并到最新课件快照。"),
        Map.entry("Deck File", "课件文件"),
        Map.entry("The frontend can use this snapshot to export a PPTX draft.", "可使用当前快照导出演示文件草稿。"),
        Map.entry("I updated the deck draft based on your latest request.", "已根据你的最新要求更新课件草稿。"),
        Map.entry("Synced to chat results", "已同步到聊天结果"),
        Map.entry("Ready for revision", "可继续修改"),
        Map.entry("Current deck", "当前课件"),
        Map.entry("AI Update", "智能助手更新"),
        Map.entry("Local AI Co-creation", "本地智能共创"),
        Map.entry("Local AI fallback synced", "本地智能兜底结果已同步"),
        Map.entry("General Subject", "待填写学科"),
        Map.entry("General Grade", "待填写学段"),
        Map.entry("40 minutes", "40 分钟"),
        Map.entry("Teaching Session", "教学共创"),
        Map.entry("AI Co-creation", "教学共创"),
        Map.entry("Build a clear lesson structure quickly.", "快速搭建清晰的课程结构。"),
        Map.entry("Create editable slide drafts for later revision.", "准备可继续修改的逐页内容草稿。"),
        Map.entry("Keep room for local edits, uploads, and PPT export.", "保留局部改稿、资料上传和课件导出的空间。"),
        Map.entry("Keep room for local edits, uploads, and export.", "保留局部改稿、资料上传和课件导出的空间。"),
        Map.entry("Hook and Question", "导入与问题"),
        Map.entry("Recall Prior Knowledge", "旧知唤醒"),
        Map.entry("Core Exploration", "核心探究"),
        Map.entry("Method Summary", "方法归纳"),
        Map.entry("Practice", "课堂练习"),
        Map.entry("Wrap-up and Transfer", "总结迁移"),
        Map.entry("Question-driven", "问题驱动"),
        Map.entry("Warm-up", "热身"),
        Map.entry("Exploration", "探究"),
        Map.entry("Synthesis", "归纳"),
        Map.entry("Interactive", "互动"),
        Map.entry("Reflection", "反思"),
        Map.entry("First draft", "首版草稿"),
        Map.entry("Ready", "待生成"),
        Map.entry("Interaction points", "互动节点"),
        Map.entry("Template fit", "模板适配度")
    );

    private static final List<Replacement> INLINE_REPLACEMENTS = List.of(
        new Replacement(Pattern.compile("Shift\\s*\\+\\s*Enter"), "组合键"),
        new Replacement(Pattern.compile("\\bEnter\\b"), "回车键"),
        new Replacement(Pattern.compile("PPTX"), "演示文件"),
        new Replacement(Pattern.compile("PPT"), "课件"),
        new Replacement(Pattern.compile("(?<![A-Za-z])AI(?![A-Za-z])"), "智能助手"),
        new Replacement(Pattern.compile("Deck"), "课件"),
        new Replacement(Pattern.compile("Slide"), "页面"),
        new Replacement(Pattern.compile("Template"), "模板"),
        new Replacement(Pattern.compile("Profile"), "个人资料"),
        new Replacement(Pattern.compile("fallback"), "兜底结果"),
        new Replacement(Pattern.compile("\\b(\\d+)\\s+minutes?\\b", Pattern.CASE_INSENSITIVE), "$1 分钟")
    );

    private DisplayTextLocalizer() {
    }

    public static String text(String value) {
        return text(value, null);
    }

    public static String text(String value, String fallback) {
        if (!StringUtils.hasText(value) || value.trim().matches("\\?+")) {
            return fallback;
        }

        String normalized = value.trim();
        String exactReplacement = EXACT_REPLACEMENTS.get(normalized);
        if (exactReplacement != null) {
            return exactReplacement;
        }

        normalized = normalized.replace("...", "……");
        for (Replacement replacement : INLINE_REPLACEMENTS) {
            normalized = replacement.pattern().matcher(normalized).replaceAll(replacement.value());
        }
        return normalized;
    }

    public static LessonBrief lessonBrief(LessonBrief brief) {
        if (brief == null) {
            return null;
        }
        brief.setTitle(text(brief.getTitle(), "新课件"));
        brief.setSubject(text(brief.getSubject(), "待填写学科"));
        brief.setGrade(text(brief.getGrade(), "待填写学段"));
        brief.setDuration(text(brief.getDuration(), "40 分钟"));
        brief.setScenario(text(brief.getScenario(), "教学共创"));
        brief.setGoals(textList(brief.getGoals()));
        brief.setNotes(text(brief.getNotes(), "这是新建课件的初始草稿，请在聊天框输入课程主题后继续生成。"));
        return brief;
    }

    public static List<SlideOutlineItem> outline(List<SlideOutlineItem> items) {
        if (items == null) {
            return new ArrayList<>();
        }
        return items.stream()
            .map(item -> new SlideOutlineItem(
                item.getId(),
                text(item.getTitle(), "课件页面"),
                text(item.getSummary(), "根据课程目标继续完善本页内容。"),
                text(item.getDuration(), "5 分钟"),
                text(item.getTone(), "课堂推进")
            ))
            .toList();
    }

    public static List<SlideDraftCard> slideDrafts(List<SlideDraftCard> slides) {
        if (slides == null) {
            return new ArrayList<>();
        }
        return slides.stream()
            .map(slide -> new SlideDraftCard(
                slide.getId(),
                text(slide.getTitle(), "课件页面"),
                text(slide.getObjective(), "明确本页教学目标。"),
                textList(slide.getBullets()),
                text(slide.getNarration(), "教师可结合课堂反馈灵活讲述。"),
                text(slide.getVisual(), "保持页面清晰，突出本页重点。")
            ))
            .toList();
    }

    public static List<InsightMetric> metrics(List<InsightMetric> metrics) {
        if (metrics == null) {
            return new ArrayList<>();
        }
        return metrics.stream()
            .map(metric -> new InsightMetric(
                text(metric.getLabel(), "课件状态"),
                text(metric.getValue(), "待更新"),
                text(metric.getDetail(), "可继续输入课程目标并生成内容。")
            ))
            .toList();
    }

    public static List<String> textList(List<String> values) {
        if (values == null) {
            return new ArrayList<>();
        }
        return values.stream()
            .map(value -> text(value, "待完善"))
            .toList();
    }

    public static Object artifactValue(Object value) {
        if (value instanceof String stringValue) {
            return text(stringValue, "待完善");
        }
        if (value instanceof List<?> list) {
            return list.stream().map(DisplayTextLocalizer::artifactValue).toList();
        }
        if (value instanceof Map<?, ?> map) {
            Map<String, Object> normalized = new LinkedHashMap<>();
            map.forEach((key, nestedValue) -> {
                String normalizedKey = String.valueOf(key);
                if ("kind".equals(normalizedKey) || "anchorId".equals(normalizedKey) || "format".equals(normalizedKey)) {
                    normalized.put(normalizedKey, nestedValue);
                } else {
                    normalized.put(normalizedKey, artifactValue(nestedValue));
                }
            });
            return normalized;
        }
        return value;
    }

    @SuppressWarnings("unchecked")
    public static List<Map<String, Object>> artifacts(List<Map<String, Object>> artifacts) {
        if (artifacts == null) {
            return new ArrayList<>();
        }
        return artifacts.stream()
            .map(artifact -> (Map<String, Object>) artifactValue(artifact))
            .toList();
    }

    private record Replacement(Pattern pattern, String value) {
    }
}
