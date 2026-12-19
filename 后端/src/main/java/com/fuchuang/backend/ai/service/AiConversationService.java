package com.fuchuang.backend.ai.service;

import com.fuchuang.backend.auth.entity.UserEntity;
import com.fuchuang.backend.common.config.AiProperties;
import com.fuchuang.backend.common.exception.BusinessException;
import com.fuchuang.backend.common.model.studio.InsightMetric;
import com.fuchuang.backend.common.model.studio.LessonBrief;
import com.fuchuang.backend.common.model.studio.RequirementItem;
import com.fuchuang.backend.common.model.studio.SelectedBlock;
import com.fuchuang.backend.common.model.studio.SlideDraftCard;
import com.fuchuang.backend.common.model.studio.SlideOutlineItem;
import com.fuchuang.backend.common.util.DisplayTextLocalizer;
import com.fuchuang.backend.common.util.JsonHelper;
import com.fuchuang.backend.decks.entity.DeckEntity;
import com.fuchuang.backend.files.entity.UploadedFileEntity;
import com.fuchuang.backend.profile.entity.TeacherProfileEntity;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class AiConversationService {

    private final OpenAiCompatibleClient openAiCompatibleClient;
    private final JsonHelper jsonHelper;
    private final AiProperties aiProperties;
    private final HumenXiaoyanConversationScript humenXiaoyanConversationScript;

    public AiGeneratedPayload generate(
        UserEntity user,
        TeacherProfileEntity profile,
        DeckEntity deck,
        List<SelectedBlock> selectedBlocks,
        List<UploadedFileEntity> attachments,
        List<RequirementItem> requirements,
        String prompt
    ) {
        // 剧本化演示流程默认关闭，只有显式开启时才生效，并在结果中标注演示模式
        if (aiProperties.isDemoScriptEnabled()) {
            Optional<AiGeneratedPayload> scriptedPayload = humenXiaoyanConversationScript.generate(deck, prompt, safe(selectedBlocks));
            if (scriptedPayload.isPresent()) {
                AiGeneratedPayload marked = normalize(scriptedPayload.get(), deck, selectedBlocks, prompt);
                marked.setMeta("演示模式 · " + marked.getMeta());
                return marked;
            }
        }

        if (!aiProperties.isEnabled() || !StringUtils.hasText(aiProperties.getApiKey())) {
            return buildLocalPayload(deck, safe(selectedBlocks), prompt);
        }

        String raw = openAiCompatibleClient.createJsonCompletion(
            buildSystemPrompt(),
            buildUserPrompt(user, profile, deck, safe(selectedBlocks), safe(attachments), safe(requirements), prompt)
        );
        try {
            return normalize(parsePayload(raw), deck, selectedBlocks, prompt);
        } catch (Exception firstError) {
            String repaired = openAiCompatibleClient.createJsonCompletion(
                "你负责修复不合法的 JSON，只返回合法 JSON，不要添加解释。",
                "请把下面内容修复为合法 JSON，保持原意，并把所有面向用户的文案改为简体中文：\n" + raw
            );
            try {
                return normalize(parsePayload(repaired), deck, selectedBlocks, prompt);
            } catch (Exception secondError) {
                throw new BusinessException(HttpStatus.BAD_GATEWAY, "智能助手返回内容解析失败");
            }
        }
    }

    private AiGeneratedPayload normalize(
        AiGeneratedPayload payload,
        DeckEntity deck,
        List<SelectedBlock> selectedBlocks,
        String prompt
    ) {
        if (payload == null) {
            throw new BusinessException(HttpStatus.BAD_GATEWAY, "智能助手未返回可用结果");
        }
        if (!StringUtils.hasText(payload.getAssistantReply())) {
            payload.setAssistantReply("已根据你的最新要求更新课件草稿。");
        }
        payload.setAssistantReply(DisplayTextLocalizer.text(payload.getAssistantReply(), "已根据你的最新要求更新课件草稿。"));
        if (!StringUtils.hasText(payload.getMeta())) {
            payload.setMeta("已同步到聊天结果");
        }
        payload.setMeta(DisplayTextLocalizer.text(payload.getMeta(), "已同步到聊天结果"));
        if (!StringUtils.hasText(payload.getStatus())) {
            payload.setStatus("可继续修改");
        }
        payload.setStatus(DisplayTextLocalizer.text(payload.getStatus(), "可继续修改"));
        if (!StringUtils.hasText(payload.getFocus())) {
            payload.setFocus(StringUtils.hasText(prompt) ? prompt.substring(0, Math.min(prompt.length(), 24)) : "智能助手更新");
        }
        payload.setFocus(DisplayTextLocalizer.text(payload.getFocus(), "智能助手更新"));
        if (!StringUtils.hasText(payload.getLastRevisionLabel())) {
            payload.setLastRevisionLabel(
                selectedBlocks == null || selectedBlocks.isEmpty() ? "当前课件" : selectedBlocks.get(0).getLabel()
            );
        }
        payload.setLastRevisionLabel(DisplayTextLocalizer.text(payload.getLastRevisionLabel(), "当前课件"));
        if (payload.getLessonBrief() == null && deck.getLessonBriefJson() != null) {
            payload.setLessonBrief(jsonHelper.fromJson(deck.getLessonBriefJson(), LessonBrief.class));
        }
        payload.setLessonBrief(DisplayTextLocalizer.lessonBrief(payload.getLessonBrief()));
        if (payload.getOutline() == null && deck.getOutlineJson() != null) {
            payload.setOutline(jsonHelper.fromList(deck.getOutlineJson(), SlideOutlineItem.class));
        }
        payload.setOutline(DisplayTextLocalizer.outline(payload.getOutline()));
        if (payload.getSlideDrafts() == null && deck.getSlideDraftsJson() != null) {
            payload.setSlideDrafts(jsonHelper.fromList(deck.getSlideDraftsJson(), SlideDraftCard.class));
        }
        payload.setSlideDrafts(DisplayTextLocalizer.slideDrafts(payload.getSlideDrafts()));
        if (payload.getMetrics() == null && deck.getMetricsJson() != null) {
            payload.setMetrics(jsonHelper.fromList(deck.getMetricsJson(), InsightMetric.class));
        }
        payload.setMetrics(DisplayTextLocalizer.metrics(payload.getMetrics()));
        if (payload.getFinalResult() == null) {
            payload.setFinalResult(false);
        }
        return payload;
    }

    private AiGeneratedPayload buildLocalPayload(DeckEntity deck, List<SelectedBlock> selectedBlocks, String prompt) {
        LessonBrief lessonBrief = deck.getLessonBriefJson() == null
            ? new LessonBrief()
            : jsonHelper.fromJson(deck.getLessonBriefJson(), LessonBrief.class);
        List<SlideOutlineItem> outline = deck.getOutlineJson() == null
            ? Collections.emptyList()
            : jsonHelper.fromList(deck.getOutlineJson(), SlideOutlineItem.class);
        List<SlideDraftCard> slideDrafts = deck.getSlideDraftsJson() == null
            ? Collections.emptyList()
            : jsonHelper.fromList(deck.getSlideDraftsJson(), SlideDraftCard.class);
        List<InsightMetric> metrics = deck.getMetricsJson() == null
            ? Collections.emptyList()
            : jsonHelper.fromList(deck.getMetricsJson(), InsightMetric.class);

        String focus = StringUtils.hasText(prompt) ? prompt.trim() : "本地智能共创";
        List<SlideDraftCard> nextSlides = slideDrafts.stream()
            .map(slide -> enhanceSlide(slide, selectedBlocks, focus))
            .toList();

        AiGeneratedPayload payload = new AiGeneratedPayload();
        payload.setAssistantReply(buildLocalReply(selectedBlocks, focus));
        payload.setMeta("本地智能兜底结果已同步");
        payload.setStatus("已生成草稿");
        payload.setFocus(focus.substring(0, Math.min(focus.length(), 48)));
        payload.setLastRevisionLabel(selectedBlocks.isEmpty() ? "整套课件" : selectedBlocks.get(0).getLabel());
        payload.setLessonBrief(lessonBrief);
        payload.setOutline(outline);
        payload.setSlideDrafts(nextSlides);
        payload.setMetrics(metrics);
        return normalize(payload, deck, selectedBlocks, prompt);
    }

    private SlideDraftCard enhanceSlide(SlideDraftCard slide, List<SelectedBlock> selectedBlocks, String focus) {
        boolean selected = selectedBlocks.stream()
            .anyMatch(block -> block.getSlideId() != null && block.getSlideId().equals(slide.getId()));
        if (!selected && !selectedBlocks.isEmpty()) {
            return slide;
        }

        SlideDraftCard next = new SlideDraftCard();
        next.setId(slide.getId());
        next.setTitle(slide.getTitle());
        next.setObjective(slide.getObjective());
        next.setBullets(slide.getBullets());
        next.setNarration(slide.getNarration());
        next.setVisual(slide.getVisual());

        if (selected) {
            next.setNarration(appendSentence(slide.getNarration(), "已结合圈选内容调整讲述节奏，重点回应：" + focus));
            next.setVisual(appendSentence(slide.getVisual(), "建议在页面上高亮本轮修改区域，方便课堂投屏确认。"));
            return next;
        }

        next.setNarration(appendSentence(slide.getNarration(), "本轮已按你的要求补充课堂追问和讲解衔接。"));
        return next;
    }

    private String buildLocalReply(List<SelectedBlock> selectedBlocks, String focus) {
        if (!selectedBlocks.isEmpty()) {
            String labels = selectedBlocks.stream()
                .map(SelectedBlock::getLabel)
                .filter(StringUtils::hasText)
                .collect(Collectors.joining("、"));
            return "已根据你圈选的" + labels + "完成局部修订，并同步更新课件草稿。";
        }
        return "已根据“" + focus + "”更新课件草稿，并生成可继续预览和导出的内容。";
    }

    private String appendSentence(String original, String addition) {
        if (!StringUtils.hasText(original)) {
            return addition;
        }
        return original.trim() + " " + addition;
    }

    private AiGeneratedPayload parsePayload(String raw) {
        String cleaned = raw == null ? "" : raw.trim();
        if (cleaned.startsWith("```")) {
            cleaned = cleaned.replaceFirst("^```json", "").replaceFirst("^```", "");
            cleaned = cleaned.replaceFirst("```$", "").trim();
        }
        return jsonHelper.fromJson(cleaned, AiGeneratedPayload.class);
    }

    private String buildSystemPrompt() {
        return "你是中文教学课件共创助手。只输出合法 JSON，不要输出 Markdown 或解释。"
            + "所有面向用户的值必须使用简体中文，禁止出现 AI、PPT、PPTX、Deck、Slide、Template、Profile、Enter、Password、Email 等英文词或缩写；"
            + "需要表达这些概念时，分别改写为智能助手、课件、演示文件、课件、页面、模板、个人资料、回车键、密码、邮箱。"
            + "JSON 字段名保持如下英文：assistantReply, meta, status, focus, lastRevisionLabel, lessonBrief, outline, slideDrafts, metrics。"
            + "lessonBrief 字段：title, subject, grade, duration, scenario, goals, notes。"
            + "outline 条目字段：id, title, summary, duration, tone。"
            + "slideDrafts 条目字段：id, title, objective, bullets, narration, visual。"
            + "metrics 条目字段：label, value, detail。";
    }

    private String buildUserPrompt(
        UserEntity user,
        TeacherProfileEntity profile,
        DeckEntity deck,
        List<SelectedBlock> selectedBlocks,
        List<UploadedFileEntity> attachments,
        List<RequirementItem> requirements,
        String prompt
    ) {
        StringBuilder builder = new StringBuilder();
        builder.append("[teacher]\n");
        builder.append("name=").append(nullSafe(user.getName())).append('\n');
        builder.append("email=").append(nullSafe(user.getEmail())).append('\n');
        if (profile != null) {
            builder.append("subject=").append(nullSafe(profile.getSubject())).append('\n');
            builder.append("gradeBand=").append(nullSafe(profile.getGradeBand())).append('\n');
            builder.append("templatePreference=").append(nullSafe(profile.getTemplatePreference())).append('\n');
            builder.append("collaborationStyle=").append(nullSafe(profile.getCollaborationStyle())).append('\n');
            builder.append("bio=").append(nullSafe(profile.getBio())).append('\n');
        }
        builder.append("[/teacher]\n\n");

        builder.append("[deck_snapshot]\n");
        builder.append("title=").append(nullSafe(deck.getTitle())).append('\n');
        builder.append("subject=").append(nullSafe(deck.getSubject())).append('\n');
        builder.append("status=").append(nullSafe(deck.getStatus())).append('\n');
        builder.append("focus=").append(nullSafe(deck.getFocus())).append('\n');
        builder.append("lessonBrief=").append(nullSafe(deck.getLessonBriefJson())).append('\n');
        builder.append("outline=").append(nullSafe(deck.getOutlineJson())).append('\n');
        builder.append("slideDrafts=").append(nullSafe(deck.getSlideDraftsJson())).append('\n');
        builder.append("metrics=").append(nullSafe(deck.getMetricsJson())).append('\n');
        builder.append("[/deck_snapshot]\n\n");

        if (!selectedBlocks.isEmpty()) {
            builder.append("[selected_blocks]\n");
            for (SelectedBlock block : selectedBlocks) {
                builder.append(nullSafe(block.getLabel())).append(" => ").append(nullSafe(block.getText()));
                if (StringUtils.hasText(block.getInstruction())) {
                    builder.append(" | instruction=").append(block.getInstruction());
                }
                builder.append('\n');
            }
            builder.append("[/selected_blocks]\n\n");
        }

        if (!attachments.isEmpty()) {
            builder.append("[attachments]\n");
            for (UploadedFileEntity attachment : attachments) {
                builder.append(nullSafe(attachment.getOriginalName()))
                    .append(" | ")
                    .append(nullSafe(attachment.getKind()))
                    .append(" | ")
                    .append(truncate(attachment.getExtractedText(), 1200))
                    .append('\n');
            }
            builder.append("[/attachments]\n\n");
        }

        if (!requirements.isEmpty()) {
            builder.append("[requirements]\n");
            builder.append(
                requirements.stream()
                    .map(item -> nullSafe(item.getLabel()) + ":" + nullSafe(item.getValue()))
                    .collect(Collectors.joining("\n"))
            );
            builder.append("\n[/requirements]\n\n");
        }

        builder.append("[user_prompt]\n").append(nullSafe(prompt)).append("\n[/user_prompt]");
        return builder.toString();
    }

    private String truncate(String value, int max) {
        if (!StringUtils.hasText(value)) {
            return "";
        }
        String normalized = value.trim().replaceAll("\\s+", " ");
        return normalized.length() <= max ? normalized : normalized.substring(0, max);
    }

    private String nullSafe(String value) {
        return value == null ? "" : value;
    }

    private <T> List<T> safe(List<T> values) {
        return values == null ? Collections.emptyList() : values;
    }
}
