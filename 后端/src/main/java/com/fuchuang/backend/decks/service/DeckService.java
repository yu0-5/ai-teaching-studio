package com.fuchuang.backend.decks.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fuchuang.backend.ai.service.AiConversationService;
import com.fuchuang.backend.ai.service.AiGeneratedPayload;
import com.fuchuang.backend.auth.entity.UserEntity;
import com.fuchuang.backend.common.exception.BusinessException;
import com.fuchuang.backend.common.model.studio.ChatMessage;
import com.fuchuang.backend.common.model.studio.ComposerAttachment;
import com.fuchuang.backend.common.model.studio.InsightMetric;
import com.fuchuang.backend.common.model.studio.LessonBrief;
import com.fuchuang.backend.common.model.studio.RecentDeckItem;
import com.fuchuang.backend.common.model.studio.RequirementItem;
import com.fuchuang.backend.common.model.studio.SelectedBlock;
import com.fuchuang.backend.common.model.studio.SlideDraftCard;
import com.fuchuang.backend.common.model.studio.SlideOutlineItem;
import com.fuchuang.backend.common.security.CurrentUserService;
import com.fuchuang.backend.common.util.JsonHelper;
import com.fuchuang.backend.common.util.DisplayTextLocalizer;
import com.fuchuang.backend.common.util.TimeFormats;
import com.fuchuang.backend.decks.dto.CreateDeckRequest;
import com.fuchuang.backend.decks.dto.DeckSnapshotResponse;
import com.fuchuang.backend.decks.dto.ExportDeckRequest;
import com.fuchuang.backend.decks.dto.SendMessageRequest;
import com.fuchuang.backend.decks.dto.SendMessageResponse;
import com.fuchuang.backend.decks.entity.DeckEntity;
import com.fuchuang.backend.decks.entity.DeckExportEntity;
import com.fuchuang.backend.decks.entity.DeckMessageEntity;
import com.fuchuang.backend.decks.mapper.DeckExportMapper;
import com.fuchuang.backend.decks.mapper.DeckMapper;
import com.fuchuang.backend.decks.mapper.DeckMessageMapper;
import com.fuchuang.backend.files.entity.UploadedFileEntity;
import com.fuchuang.backend.files.service.FileService;
import com.fuchuang.backend.profile.entity.TeacherProfileEntity;
import com.fuchuang.backend.profile.mapper.TeacherProfileMapper;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class DeckService {

    private final CurrentUserService currentUserService;
    private final TeacherProfileMapper teacherProfileMapper;
    private final DeckMapper deckMapper;
    private final DeckMessageMapper deckMessageMapper;
    private final DeckExportMapper deckExportMapper;
    private final FileService fileService;
    private final AiConversationService aiConversationService;
    private final DeckDefaultsFactory deckDefaultsFactory;
    private final DeckArtifactFactory deckArtifactFactory;
    private final JsonHelper jsonHelper;

    @Transactional
    public DeckSnapshotResponse createDeck(CreateDeckRequest request) {
        UserEntity user = currentUserService.requireCurrentUser();
        TeacherProfileEntity profile = teacherProfileMapper.selectById(user.getId());
        String templateId = resolveTemplateId(request == null ? null : request.templateId(), profile);
        LessonBrief lessonBrief = deckDefaultsFactory.initialLessonBrief(request == null ? null : request.title(), request == null ? null : request.subject(), profile);
        List<SlideOutlineItem> outline = deckDefaultsFactory.initialOutline();
        List<SlideDraftCard> slideDrafts = deckDefaultsFactory.initialSlideDrafts(lessonBrief.getSubject());
        List<InsightMetric> metrics = deckDefaultsFactory.initialMetrics();

        DeckEntity deck = new DeckEntity();
        deck.setUserId(user.getId());
        deck.setTitle(lessonBrief.getTitle());
        deck.setSubject(lessonBrief.getSubject());
        deck.setStatus("新建草稿");
        deck.setFocus("等待输入课程目标");
        deck.setTemplateId(templateId);
        deck.setLastRevisionLabel("初始草稿");
        deck.setLessonBriefJson(jsonHelper.toJson(lessonBrief));
        deck.setOutlineJson(jsonHelper.toJson(outline));
        deck.setSlideDraftsJson(jsonHelper.toJson(slideDrafts));
        deck.setMetricsJson(jsonHelper.toJson(metrics));
        deck.setExportCount(0);
        deckMapper.insert(deck);
        return buildSnapshot(deck, Collections.emptyList());
    }

    public List<RecentDeckItem> recentDecks() {
        UserEntity user = currentUserService.requireCurrentUser();
        return deckMapper.selectList(new LambdaQueryWrapper<DeckEntity>()
                .eq(DeckEntity::getUserId, user.getId())
                .orderByDesc(DeckEntity::getUpdatedAt)
                .last("limit 20"))
            .stream()
            .map(this::buildRecentDeckItem)
            .toList();
    }

    public DeckSnapshotResponse getDeck(Long deckId) {
        DeckEntity deck = requireOwnedDeck(deckId);
        return buildSnapshot(deck, loadMessages(deckId));
    }

    @Transactional
    public void deleteDeck(Long deckId) {
        deleteDecks(List.of(deckId));
    }

    @Transactional
    public void deleteDecks(List<Long> deckIds) {
        UserEntity user = currentUserService.requireCurrentUser();
        List<Long> ids = deckIds == null
            ? Collections.emptyList()
            : deckIds.stream().filter(Objects::nonNull).distinct().toList();

        if (ids.isEmpty()) {
            return;
        }

        List<DeckEntity> ownedDecks = deckMapper.selectList(new LambdaQueryWrapper<DeckEntity>()
            .eq(DeckEntity::getUserId, user.getId())
            .in(DeckEntity::getId, ids));

        if (ownedDecks.size() != ids.size()) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "课件不存在");
        }

        deckMessageMapper.delete(new LambdaQueryWrapper<DeckMessageEntity>()
            .in(DeckMessageEntity::getDeckId, ids));
        deckExportMapper.delete(new LambdaQueryWrapper<DeckExportEntity>()
            .in(DeckExportEntity::getDeckId, ids));
        deckMapper.delete(new LambdaQueryWrapper<DeckEntity>()
            .eq(DeckEntity::getUserId, user.getId())
            .in(DeckEntity::getId, ids));
    }

    @Transactional
    public SendMessageResponse sendMessage(Long deckId, SendMessageRequest request) {
        UserEntity user = currentUserService.requireCurrentUser();
        DeckEntity deck = requireOwnedDeck(deckId);
        TeacherProfileEntity profile = teacherProfileMapper.selectById(user.getId());
        List<SelectedBlock> selectedBlocks = request.selectedBlocks() == null ? Collections.emptyList() : request.selectedBlocks();
        List<RequirementItem> requirements = request.requirements() == null ? Collections.emptyList() : request.requirements();
        List<UploadedFileEntity> attachmentEntities = resolveAttachments(request.attachmentIds());
        List<ComposerAttachment> attachments = attachmentEntities.stream().map(this::toComposerAttachment).toList();

        DeckMessageEntity userMessage = new DeckMessageEntity();
        userMessage.setDeckId(deck.getId());
        userMessage.setUserId(user.getId());
        userMessage.setRole("user");
        userMessage.setText(StringUtils.hasText(request.displayText()) ? request.displayText() : request.prompt());
        userMessage.setMeta("已发送");
        userMessage.setAttachmentsJson(jsonHelper.toJson(attachments));
        userMessage.setArtifactsJson(null);
        deckMessageMapper.insert(userMessage);

        AiGeneratedPayload payload = aiConversationService.generate(user, profile, deck, selectedBlocks, attachmentEntities, requirements, request.prompt());
        deck.setTitle(payload.getLessonBrief().getTitle());
        deck.setSubject(payload.getLessonBrief().getSubject());
        deck.setStatus(payload.getStatus());
        deck.setFocus(payload.getFocus());
        deck.setLastRevisionLabel(payload.getLastRevisionLabel());
        deck.setLessonBriefJson(jsonHelper.toJson(payload.getLessonBrief()));
        deck.setOutlineJson(jsonHelper.toJson(payload.getOutline()));
        deck.setSlideDraftsJson(jsonHelper.toJson(payload.getSlideDrafts()));
        deck.setMetricsJson(jsonHelper.toJson(payload.getMetrics()));
        deckMapper.updateById(deck);

        List<Map<String, Object>> artifacts = new ArrayList<>();
        boolean shouldAttachArtifacts = Boolean.TRUE.equals(payload.getFinalResult())
            || !payload.getOutline().isEmpty()
            || !payload.getSlideDrafts().isEmpty();
        if (shouldAttachArtifacts) {
            List<String> changes = buildRevisionChanges(selectedBlocks, payload);
            boolean humenXiaoyanScriptOutput = payload.getLessonBrief() != null
                && "虎门销烟".equals(payload.getLessonBrief().getTitle());
            boolean shouldShowContentArtifacts = !(humenXiaoyanScriptOutput && Boolean.TRUE.equals(payload.getFinalResult()));
            if (shouldShowContentArtifacts) {
                artifacts.add(deckArtifactFactory.outlineArtifact(payload.getOutline()));
                artifacts.add(deckArtifactFactory.slidesArtifact(payload.getSlideDrafts()));
            }
            if (!humenXiaoyanScriptOutput && shouldShowContentArtifacts) {
                artifacts.add(deckArtifactFactory.revisionArtifact(payload.getLastRevisionLabel(), changes));
            }
            if (Boolean.TRUE.equals(payload.getFinalResult()) && StringUtils.hasText(payload.getLessonPlanDownloadUrl())) {
                artifacts.add(deckArtifactFactory.deliverableArtifact(
                    "教案文件",
                    "已绑定教师提供的完整 Word 教案，可预览和下载。",
                    StringUtils.hasText(payload.getLessonPlanFileName()) ? payload.getLessonPlanFileName() : deck.getTitle() + "-完整教案.docx",
                    "docx",
                    0,
                    "虎门销烟完整教案",
                    payload.getLessonPlanDownloadUrl(),
                    payload.getLessonPlanPreviewUrl()
                ));
            }
            if (Boolean.TRUE.equals(payload.getFinalResult()) && !payload.getSlideDrafts().isEmpty()) {
                artifacts.add(deckArtifactFactory.deliverableArtifact(
                    "演示文件",
                    "已根据确认后的逐页内容生成配套演示文件，可预览或下载。",
                    StringUtils.hasText(payload.getDeliverableFileName()) ? payload.getDeliverableFileName() : deck.getTitle() + "-课件演示文件.pptx",
                    "pptx",
                    payload.getSlideDrafts().size(),
                    payload.getLastRevisionLabel(),
                    payload.getDeliverableDownloadUrl(),
                    payload.getDeliverablePreviewUrl()
                ));
            }
            if (Boolean.TRUE.equals(payload.getFinalResult()) && StringUtils.hasText(payload.getInteractiveGameDownloadUrl())) {
                artifacts.add(deckArtifactFactory.deliverableArtifact(
                    "互动游戏",
                    "已附上配套的虎门销烟课堂互动小游戏，可预览或下载。",
                    StringUtils.hasText(payload.getInteractiveGameFileName()) ? payload.getInteractiveGameFileName() : deck.getTitle() + "-课堂互动小游戏.html",
                    "html",
                    0,
                    "虎门销烟课堂互动小游戏",
                    payload.getInteractiveGameDownloadUrl(),
                    payload.getInteractiveGamePreviewUrl()
                ));
            }
        }

        DeckMessageEntity assistantMessage = new DeckMessageEntity();
        assistantMessage.setDeckId(deck.getId());
        assistantMessage.setUserId(user.getId());
        assistantMessage.setRole("assistant");
        assistantMessage.setText(payload.getAssistantReply());
        assistantMessage.setMeta(payload.getMeta());
        assistantMessage.setAttachmentsJson(null);
        assistantMessage.setArtifactsJson(jsonHelper.toJson(artifacts));
        deckMessageMapper.insert(assistantMessage);

        DeckSnapshotResponse snapshot = buildSnapshot(deck, loadMessages(deck.getId()));
        ChatMessage assistant = toChatMessage(assistantMessage);
        return new SendMessageResponse(assistant, snapshot, snapshot.recentDeckItem());
    }

    @Transactional
    public RecentDeckItem recordExport(Long deckId, ExportDeckRequest request) {
        DeckEntity deck = requireOwnedDeck(deckId);
        UserEntity user = currentUserService.requireCurrentUser();
        String format = StringUtils.hasText(request.format()) ? request.format().trim().toLowerCase() : "pptx";
        if (!List.of("pptx", "docx", "html").contains(format)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "目前仅支持导出 docx、pptx 或 html 文件");
        }
        DeckExportEntity export = new DeckExportEntity();
        export.setDeckId(deckId);
        export.setUserId(user.getId());
        export.setFormat(format);
        export.setSourceLabel(request.sourceLabel());
        deckExportMapper.insert(export);

        deck.setExportCount((deck.getExportCount() == null ? 0 : deck.getExportCount()) + 1);
        deck.setLastExportedAt(LocalDateTime.now());
        deck.setStatus("已导出");
        deckMapper.updateById(deck);
        return buildRecentDeckItem(deck);
    }

    private List<UploadedFileEntity> resolveAttachments(List<String> attachmentIds) {
        if (attachmentIds == null || attachmentIds.isEmpty()) {
            return Collections.emptyList();
        }
        List<UploadedFileEntity> attachments = new ArrayList<>();
        for (String attachmentId : attachmentIds) {
            attachments.add(fileService.requireOwnedFile(Long.parseLong(attachmentId)));
        }
        return attachments;
    }

    private DeckEntity requireOwnedDeck(Long deckId) {
        UserEntity user = currentUserService.requireCurrentUser();
        DeckEntity deck = deckMapper.selectOne(new LambdaQueryWrapper<DeckEntity>()
            .eq(DeckEntity::getId, deckId)
            .eq(DeckEntity::getUserId, user.getId())
            .last("limit 1"));
        if (deck == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "课件不存在");
        }
        return deck;
    }

    private DeckSnapshotResponse buildSnapshot(DeckEntity deck, List<ChatMessage> messages) {
        LessonBrief lessonBrief = DisplayTextLocalizer.lessonBrief(jsonHelper.fromJson(deck.getLessonBriefJson(), LessonBrief.class));
        List<SlideOutlineItem> outline = DisplayTextLocalizer.outline(jsonHelper.fromList(deck.getOutlineJson(), SlideOutlineItem.class));
        List<SlideDraftCard> slideDrafts = DisplayTextLocalizer.slideDrafts(jsonHelper.fromList(deck.getSlideDraftsJson(), SlideDraftCard.class));
        List<InsightMetric> metrics = DisplayTextLocalizer.metrics(jsonHelper.fromList(deck.getMetricsJson(), InsightMetric.class));
        return new DeckSnapshotResponse(lessonBrief, outline, slideDrafts, messages, metrics, deck.getTemplateId(), buildRecentDeckItem(deck));
    }

    private RecentDeckItem buildRecentDeckItem(DeckEntity deck) {
        int slideCount = jsonHelper.fromList(deck.getSlideDraftsJson(), SlideDraftCard.class).size();
        return new RecentDeckItem(
            String.valueOf(deck.getId()),
            cleanDisplayText(deck.getTitle(), "未命名课件"),
            cleanDisplayText(deck.getSubject(), "待填写学科"),
            cleanDisplayText(deck.getStatus(), "新建草稿"),
            TimeFormats.formatDisplay(deck.getUpdatedAt()),
            slideCount + " 页",
            cleanDisplayText(deck.getFocus(), "智能助手已整理重点")
        );
    }

    private List<ChatMessage> loadMessages(Long deckId) {
        return deckMessageMapper.selectList(new LambdaQueryWrapper<DeckMessageEntity>()
                .eq(DeckMessageEntity::getDeckId, deckId)
                .orderByAsc(DeckMessageEntity::getCreatedAt)
                .orderByAsc(DeckMessageEntity::getId))
            .stream()
            .map(this::toChatMessage)
            .toList();
    }

    private ChatMessage toChatMessage(DeckMessageEntity entity) {
        List<ComposerAttachment> attachments = entity.getAttachmentsJson() == null
            ? Collections.emptyList()
            : jsonHelper.fromList(entity.getAttachmentsJson(), ComposerAttachment.class);
        List<Map<String, Object>> artifacts = entity.getArtifactsJson() == null
            ? Collections.emptyList()
            : DisplayTextLocalizer.artifacts(jsonHelper.fromJson(entity.getArtifactsJson(), new TypeReference<List<Map<String, Object>>>() { }));
        String text = "assistant".equals(entity.getRole())
            ? DisplayTextLocalizer.text(entity.getText(), "已根据你的最新要求更新课件草稿。")
            : entity.getText();
        String meta = DisplayTextLocalizer.text(entity.getMeta(), "assistant".equals(entity.getRole()) ? "已同步到聊天结果" : "已发送");
        return new ChatMessage(entity.getId(), entity.getRole(), text, meta, null, artifacts, attachments);
    }

    private ComposerAttachment toComposerAttachment(UploadedFileEntity entity) {
        return new ComposerAttachment(String.valueOf(entity.getId()), entity.getOriginalName(), com.fuchuang.backend.common.util.FileLabelUtils.formatFileSize(entity.getSizeBytes()), entity.getMimeType(), entity.getKind(), "image".equals(entity.getKind()) ? "/api/files/" + entity.getId() + "/content" : null);
    }

    private String resolveTemplateId(String requested, TeacherProfileEntity profile) {
        if (StringUtils.hasText(requested)) {
            return requested;
        }
        if (profile != null && StringUtils.hasText(profile.getTemplatePreference())) {
            return profile.getTemplatePreference();
        }
        return "atlas";
    }

    private List<String> buildRevisionChanges(List<SelectedBlock> selectedBlocks, AiGeneratedPayload payload) {
        if (selectedBlocks == null || selectedBlocks.isEmpty()) {
            return List.of(
                "已同步课件大纲与逐页草稿",
                "已保留课堂提问与局部改稿空间",
                "确认内容无误后再生成完整教案和演示文件"
            );
        }
        return selectedBlocks.stream().map(block -> "已根据「" + block.getLabel() + "」完成局部修订").toList();
    }

    private String cleanDisplayText(String value, String fallback) {
        return DisplayTextLocalizer.text(value, fallback);
    }
}
