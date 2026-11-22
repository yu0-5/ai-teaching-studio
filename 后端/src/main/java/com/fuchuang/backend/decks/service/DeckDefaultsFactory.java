package com.fuchuang.backend.decks.service;

import com.fuchuang.backend.common.model.studio.InsightMetric;
import com.fuchuang.backend.common.model.studio.LessonBrief;
import com.fuchuang.backend.common.model.studio.SlideDraftCard;
import com.fuchuang.backend.common.model.studio.SlideOutlineItem;
import com.fuchuang.backend.profile.entity.TeacherProfileEntity;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class DeckDefaultsFactory {

    public LessonBrief initialLessonBrief(String title, String subject, TeacherProfileEntity profile) {
        String resolvedSubject = StringUtils.hasText(subject) ? subject : defaultText(profile == null ? null : profile.getSubject(), "待填写学科");
        String resolvedTitle = StringUtils.hasText(title) ? title : "新课件";
        return new LessonBrief(
            resolvedTitle,
            resolvedSubject,
            defaultText(profile == null ? null : profile.getGradeBand(), "待填写学段"),
            "40 分钟",
            "教学共创",
            List.of(
                "先明确课程目标与学情，再生成课件结构。",
                "准备可继续修改的逐页内容草稿。",
                "保留局部改稿、资料上传和课件导出的空间。"
            ),
            "这是新建课件的初始草稿，请在聊天框输入课程主题后继续生成。"
        );
    }

    public List<SlideOutlineItem> initialOutline() {
        return List.of(
            new SlideOutlineItem(1, "导入与问题", "用贴近课堂的情境提出核心问题。", "3 分钟", "问题驱动"),
            new SlideOutlineItem(2, "旧知唤醒", "连接学生已有经验，为新内容做铺垫。", "5 分钟", "热身"),
            new SlideOutlineItem(3, "核心探究", "通过观察、比较或证据推进概念理解。", "10 分钟", "探究"),
            new SlideOutlineItem(4, "方法归纳", "把发现收束成可复用的方法或公式。", "7 分钟", "归纳"),
            new SlideOutlineItem(5, "课堂练习", "设置基础与拓展练习，并预留追问空间。", "10 分钟", "互动"),
            new SlideOutlineItem(6, "总结迁移", "收束本课要点，并连接下一步学习任务。", "5 分钟", "反思")
        );
    }

    public List<SlideDraftCard> initialSlideDrafts(String subject) {
        String resolvedSubject = StringUtils.hasText(subject) ? subject : "本课主题";
        return List.of(
            new SlideDraftCard(1, "导入与问题", "用一个具体问题把学生带入课堂。", List.of("标题聚焦本课主题。", "用一张强提示卡承载核心问题。", "开场 20 秒内抛出第一个问题。"), "先让学生表达判断，再揭示课堂结构。", "大标题配一张问题卡，整体保持清爽对比。"),
            new SlideDraftCard(2, "旧知唤醒", "激活与" + resolvedSubject + "相关的已有经验。", List.of("从低门槛复习任务开始。", "用双栏对比连接旧知与新知。", "本页保持简短，承担过渡作用。"), "节奏要快，把旧知自然连接到新课。", "双栏布局配清晰的过渡提示。"),
            new SlideDraftCard(3, "核心探究", "先让学生观察和判断，再进入分析。", List.of("展示 2 到 3 个例子或证据。", "收集学生的不同猜想。", "用教师追问把关键点显出来。"), "不要过早给答案，先保留学生思考空间。", "中部突出关键视觉，预留课堂互动区域。"),
            new SlideDraftCard(4, "方法归纳", "把探究过程收束成可复用的方法。", List.of("展示转化或推理路径。", "突出关键对应关系。", "用一种强调色标记最终结论。"), "这一页负责闭环，不再堆叠额外解释。", "中心方法卡配少量辅助注释。"),
            new SlideDraftCard(5, "课堂练习", "检查学生是否能独立应用本课方法。", List.of("先做一道基础题。", "再做一道稍有变化的题。", "保留教师追问空间，不一次性暴露全部答案。"), "先让学生判断，再说明理由。", "分层练习卡片配回答区域。"),
            new SlideDraftCard(6, "总结迁移", "总结本课，并指向下一步学习。", List.of("用一句话收束核心方法。", "补充 1 到 2 个常见易错点。", "预告作业或下一课主题。"), "结尾要利落，让学生带走一个可复用方法。", "总结条配紧凑复盘面板。")
        );
    }

    public List<InsightMetric> initialMetrics() {
        return List.of(
            new InsightMetric("首版草稿", "待生成", "工作台已准备好，可继续输入课程目标。"),
            new InsightMetric("互动节点", "3 个", "草稿预留提问、探究和练习空间。"),
            new InsightMetric("模板适配度", "90%", "默认输出适合结构化教学课件。")
        );
    }

    private String defaultText(String value, String fallback) {
        return StringUtils.hasText(value) ? value : fallback;
    }
}
