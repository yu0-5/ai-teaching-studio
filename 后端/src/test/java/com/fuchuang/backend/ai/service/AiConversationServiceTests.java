package com.fuchuang.backend.ai.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.startsWith;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fuchuang.backend.auth.entity.UserEntity;
import com.fuchuang.backend.common.config.AiProperties;
import com.fuchuang.backend.common.model.studio.InsightMetric;
import com.fuchuang.backend.common.model.studio.LessonBrief;
import com.fuchuang.backend.common.model.studio.SelectedBlock;
import com.fuchuang.backend.common.model.studio.SlideDraftCard;
import com.fuchuang.backend.common.model.studio.SlideOutlineItem;
import com.fuchuang.backend.common.util.JsonHelper;
import com.fuchuang.backend.decks.entity.DeckEntity;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AiConversationServiceTests {

    private OpenAiCompatibleClient client;
    private JsonHelper jsonHelper;
    private AiProperties aiProperties;
    private AiConversationService service;

    @BeforeEach
    void setUp() {
        client = mock(OpenAiCompatibleClient.class);
        jsonHelper = new JsonHelper(new ObjectMapper());
        aiProperties = new AiProperties();
        aiProperties.setEnabled(true);
        aiProperties.setApiKey("test-key");
        aiProperties.setBaseUrl("http://localhost");
        aiProperties.setModel("test-model");
        aiProperties.setDemoScriptEnabled(false);
        service = new AiConversationService(client, jsonHelper, aiProperties, new HumenXiaoyanConversationScript());
    }

    @Test
    void invalidJsonIsRepairedBySecondModelCall() {
        String invalid = "```json\n{ \"assistantReply\": \"缺少结尾\" \n```";
        String valid = """
            {
              "assistantReply": "已根据要求更新课件草稿",
              "meta": "已同步",
              "status": "可继续修改",
              "focus": "分数概念",
              "lastRevisionLabel": "当前课件",
              "finalResult": false,
              "lessonBrief": {
                "title": "分数的初步认识", "subject": "小学数学", "grade": "三年级",
                "duration": "40 分钟", "scenario": "新授课", "goals": ["理解分数的意义"], "notes": ""
              },
              "outline": [
                {"id": 1, "title": "情境导入", "summary": "分披萨", "duration": "5 分钟", "tone": "轻快"}
              ],
              "slideDrafts": [
                {"id": 1, "title": "情境导入", "objective": "认识分数", "bullets": ["平均分", "每份一样大"],
                 "narration": "同学们想一想", "visual": "披萨图示"}
              ],
              "metrics": []
            }
            """;
        when(client.createJsonCompletion(anyString(), anyString())).thenReturn(invalid, valid);

        AiGeneratedPayload payload = service.generate(
            sampleUser(), null, sampleDeck(), List.of(), List.of(), List.of(), "请生成课件"
        );

        assertThat(payload.getAssistantReply()).isEqualTo("已根据要求更新课件草稿");
        assertThat(payload.getLessonBrief().getTitle()).isEqualTo("分数的初步认识");
        assertThat(payload.getSlideDrafts()).hasSize(1);
        // 第一次是正常生成，第二次是修复非法 JSON
        verify(client).createJsonCompletion(startsWith("你是中文教学课件共创助手"), anyString());
        verify(client).createJsonCompletion(contains("你负责修复不合法的 JSON"), anyString());
        verify(client, times(2)).createJsonCompletion(anyString(), anyString());
    }

    @Test
    void scriptedDemoIsDisabledByDefaultAndMarkedWhenEnabled() {
        DeckEntity deck = sampleDeck();
        deck.setFocus("确认课时与教学取向"); // 剧本第二阶段才会响应的焦点
        String valid = """
            {
              "assistantReply": "真实模型回复",
              "meta": "模型生成",
              "status": "已生成草稿",
              "focus": "确认课时与教学取向",
              "lastRevisionLabel": "当前课件",
              "finalResult": false,
              "lessonBrief": {"title": "真实课题", "subject": "语文", "grade": "五年级", "duration": "40 分钟", "scenario": "新授", "goals": [], "notes": ""},
              "outline": [],
              "slideDrafts": [],
              "metrics": []
            }
            """;
        when(client.createJsonCompletion(anyString(), anyString())).thenReturn(valid);

        // 默认关闭：不命中剧本，走真实模型
        AiGeneratedPayload realPayload = service.generate(
            sampleUser(), null, deck, List.of(), List.of(), List.of(), "继续"
        );
        assertThat(realPayload.getAssistantReply()).isEqualTo("真实模型回复");
        assertThat(realPayload.getMeta()).doesNotStartWith("演示模式");
        verify(client, times(1)).createJsonCompletion(anyString(), anyString());

        // 显式开启：命中剧本，并明确标注演示模式，不调用模型
        aiProperties.setDemoScriptEnabled(true);
        AiGeneratedPayload demoPayload = service.generate(
            sampleUser(), null, deck, List.of(), List.of(), List.of(), "继续"
        );
        assertThat(demoPayload.getMeta()).startsWith("演示模式");
        verify(client, times(1)).createJsonCompletion(anyString(), anyString());
    }

    @Test
    void selectionRevisionOnlyTouchesSelectedSlideInLocalFallback() {
        aiProperties.setEnabled(false); // 走本地兜底，不调用模型
        DeckEntity deck = sampleDeck();
        SelectedBlock selected = new SelectedBlock(
            "sel-2-bullet", "slide-2", "第 02 页要点", "平行四边形的面积等于底乘高", "再举一个生活例子", true,
            "slide-bullet", 2, 0
        );

        AiGeneratedPayload payload = service.generate(
            sampleUser(), null, deck, List.of(selected), List.of(), List.of(), "请补充生活例子"
        );

        SlideDraftCard first = payload.getSlideDrafts().get(0);
        SlideDraftCard second = payload.getSlideDrafts().get(1);
        // 未选中的第 1 页保持原样
        assertThat(first.getNarration()).isEqualTo("第一页讲述");
        assertThat(first.getVisual()).isEqualTo("第一页图示");
        // 只有被选中的第 2 页被修改
        assertThat(second.getNarration()).contains("已结合圈选内容调整讲述节奏").contains("请补充生活例子");
        assertThat(second.getVisual()).contains("建议在页面上高亮本轮修改区域");
        verify(client, never()).createJsonCompletion(anyString(), anyString());
    }

    private UserEntity sampleUser() {
        UserEntity user = new UserEntity();
        user.setId(1L);
        user.setName("测试教师");
        user.setEmail("teacher@example.com");
        return user;
    }

    private DeckEntity sampleDeck() {
        LessonBrief brief = new LessonBrief();
        brief.setTitle("平行四边形的面积");
        brief.setSubject("小学数学");
        brief.setGrade("五年级");
        brief.setDuration("40 分钟");
        brief.setScenario("新授课");
        brief.setGoals(new ArrayList<>(List.of("推导面积公式")));
        brief.setNotes("");

        List<SlideOutlineItem> outline = new ArrayList<>(List.of(
            outline(1, "情境导入"),
            outline(2, "探究公式")
        ));
        List<SlideDraftCard> slides = new ArrayList<>(List.of(
            slide(1, "情境导入", "第一页讲述", "第一页图示"),
            slide(2, "探究公式", "第二页讲述", "第二页图示")
        ));
        List<InsightMetric> metrics = new ArrayList<>();

        DeckEntity deck = new DeckEntity();
        deck.setId(10L);
        deck.setUserId(1L);
        deck.setTitle(brief.getTitle());
        deck.setSubject(brief.getSubject());
        deck.setStatus("新建草稿");
        deck.setFocus("等待输入课程目标");
        deck.setLessonBriefJson(jsonHelper.toJson(brief));
        deck.setOutlineJson(jsonHelper.toJson(outline));
        deck.setSlideDraftsJson(jsonHelper.toJson(slides));
        deck.setMetricsJson(jsonHelper.toJson(metrics));
        return deck;
    }

    private SlideOutlineItem outline(int id, String title) {
        SlideOutlineItem item = new SlideOutlineItem();
        item.setId(id);
        item.setTitle(title);
        item.setSummary(title + "概要");
        item.setDuration("10 分钟");
        item.setTone("探究");
        return item;
    }

    private SlideDraftCard slide(int id, String title, String narration, String visual) {
        SlideDraftCard card = new SlideDraftCard();
        card.setId(id);
        card.setTitle(title);
        card.setObjective(title + "目标");
        card.setBullets(new ArrayList<>(List.of(title + "要点一", title + "要点二")));
        card.setNarration(narration);
        card.setVisual(visual);
        return card;
    }
}