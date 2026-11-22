package com.fuchuang.backend.ai.service;

import com.fuchuang.backend.common.model.studio.InsightMetric;
import com.fuchuang.backend.common.model.studio.LessonBrief;
import com.fuchuang.backend.common.model.studio.SelectedBlock;
import com.fuchuang.backend.common.model.studio.SlideDraftCard;
import com.fuchuang.backend.common.model.studio.SlideOutlineItem;
import com.fuchuang.backend.decks.entity.DeckEntity;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class HumenXiaoyanConversationScript {

    private static final String FOCUS_ASK_DURATION = "确认课时与教学取向";
    private static final String FOCUS_ASK_CONTENT = "确认重点内容与课堂风格";
    private static final String FOCUS_ASK_GOAL = "确认教学目标层次";
    private static final String FOCUS_ASK_DIFFICULTY = "确认难点与参与感";
    private static final String FOCUS_CONFIRM_REQUIREMENTS = "确认最终需求";
    private static final String FOCUS_DRAFT_READY = "大纲与逐页内容待修改";
    private static final String FOCUS_DRAFT_REVISED = "大纲与逐页内容已修改";
    private static final String FOCUS_FINAL_FILES = "教案与演示文件已生成";

    public Optional<AiGeneratedPayload> generate(DeckEntity deck, String prompt, List<SelectedBlock> selectedBlocks) {
        String normalizedPrompt = normalize(prompt);
        String focus = deck == null ? "" : nullSafe(deck.getFocus());
        List<SelectedBlock> selections = selectedBlocks == null ? Collections.emptyList() : selectedBlocks;

        if (isDraftFocus(focus) && isGenerateFilesRequest(normalizedPrompt)) {
            return Optional.of(finalFilesStage());
        }
        if (isDraftFocus(focus) && (hasSelectedRevision(selections) || isRevisionRequest(normalizedPrompt))) {
            return Optional.of(revisedDraftStage(selections));
        }
        if (FOCUS_ASK_DURATION.equals(focus)) {
            return Optional.of(stageTwo());
        }
        if (FOCUS_ASK_CONTENT.equals(focus)) {
            return Optional.of(stageThree());
        }
        if (FOCUS_ASK_GOAL.equals(focus)) {
            return Optional.of(stageFour());
        }
        if (FOCUS_ASK_DIFFICULTY.equals(focus)) {
            return Optional.of(stageFive());
        }
        if (FOCUS_CONFIRM_REQUIREMENTS.equals(focus) && isFinalConfirmation(normalizedPrompt)) {
            return Optional.of(initialDraftStage());
        }
        if (!isScriptFocus(focus) && isOpeningPrompt(normalizedPrompt)) {
            return Optional.of(stageOne());
        }

        return Optional.empty();
    }

    private AiGeneratedPayload stageOne() {
        return payload(
            """
            可以。我先帮您把课的方向捋清楚。
            这节课您打算上 1 课时还是 2 课时？
            更偏向知识梳理，还是想突出家国情怀和价值引导？
            """.trim(),
            "已识别课程主题",
            "需求确认中",
            FOCUS_ASK_DURATION,
            "主题与产出确认",
            brief("待确认", "教案与课件大纲共创", List.of("生成教案和课件大纲", "加入课堂互动环节"), "已识别主题为《虎门销烟》，正在确认课时与教学取向。"),
            Collections.emptyList(),
            Collections.emptyList(),
            metrics("第 1 步", "已确认主题", "下一步确认课时与价值取向。"),
            false
        );
    }

    private AiGeneratedPayload stageTwo() {
        return payload(
            """
            明白了。那我再确认两点：
            一是这节课您想让学生重点记住哪些内容？
            二是课堂风格希望稳一点，还是稍微活一点？
            """.trim(),
            "已补全课时与取向",
            "需求确认中",
            FOCUS_ASK_CONTENT,
            "课时与教学取向确认",
            brief("45 分钟", "基础知识与价值引导并重", List.of("1 课时完成", "先讲清基础知识", "自然带出家国情怀"), "已确认 45 分钟课堂节奏，先建立史实框架，再自然引导价值认识。"),
            Collections.emptyList(),
            Collections.emptyList(),
            metrics("第 2 步", "课时已确认", "下一步确认重点内容和课堂风格。"),
            false
        );
    }

    private AiGeneratedPayload stageThree() {
        return payload(
            """
            好，我记一下：

            - 课时：1 课时
            - 重点：背景、经过、意义、与鸦片战争的联系
            - 风格：清晰、稳妥、略有互动

            我继续问一下：
            这节课的教学目标，您更希望学生达到“会说出史实”，还是“能分析原因和影响”？
            """.trim(),
            "已补全重点与风格",
            "需求确认中",
            FOCUS_ASK_GOAL,
            "重点内容与课堂风格确认",
            brief("45 分钟", "清晰稳妥、略有互动", List.of("掌握背景、经过、意义", "理解与鸦片战争的联系", "课堂表达不过度花哨"), "已确认重点内容和课堂风格，继续确认教学目标层次。"),
            Collections.emptyList(),
            Collections.emptyList(),
            metrics("第 3 步", "重点已确认", "下一步确认目标层次。"),
            false
        );
    }

    private AiGeneratedPayload stageFour() {
        return payload(
            "了解。那这节课的难点，我建议放在“虎门销烟的历史意义”和“禁烟与鸦片战争的关系”上，您看合适吗？",
            "已补全目标层次",
            "需求确认中",
            FOCUS_ASK_DIFFICULTY,
            "教学目标确认",
            brief("45 分钟", "史实掌握与原因分析并重", List.of("能说出关键史实", "能理解禁烟原因", "能分析禁烟与战争爆发的关系"), "已确认基础层面和拔高层面的教学目标，继续确认本课难点与参与感设计。"),
            Collections.emptyList(),
            Collections.emptyList(),
            metrics("第 4 步", "目标已确认", "下一步确认难点和课堂参与感。"),
            false
        );
    }

    private AiGeneratedPayload stageFive() {
        return payload(
            """
            收到。结尾我会用一句简洁的话联系现实，比如“珍爱生命，远离毒品”，但重点仍放在历史认识上。
            我先为您汇总一下目前确认的需求：

            - 八年级三班历史，1 课时，45 分钟
            - 授课教师：刘昊洋
            - 主题：虎门销烟
            - 目标：掌握背景、经过、意义，理解与鸦片战争的联系
            - 风格：稳妥清晰、略有互动
            - 导入：文字设问，不用图片
            - 人物重点：突出林则徐
            - 课件大纲含逐页内容：简洁，不堆字，一页一个中心
            - 课堂互动：生成小游戏
            - 结尾：可轻带现实禁毒教育，但不过度展开

            您看这样可以吗？
            """.trim(),
            "已汇总完整需求",
            "待确认生成大纲",
            FOCUS_CONFIRM_REQUIREMENTS,
            "最终需求汇总",
            brief("45 分钟", "稳妥清晰、略有互动", List.of("掌握背景、经过、意义", "理解与鸦片战争的联系", "突出林则徐与民族精神", "加入课堂小游戏和现实联系"), "需求已汇总，等待教师确认后先生成课件大纲与逐页具体内容，不生成演示文件。"),
            Collections.emptyList(),
            Collections.emptyList(),
            metrics("第 5 步", "需求待确认", "确认后只生成大纲与逐页具体内容。"),
            false
        );
    }

    private AiGeneratedPayload initialDraftStage() {
        return payload(
            """
            好的，下面为您生成课件大纲与逐页具体内容。

            本阶段只返回大纲和逐页内容草稿，不生成演示文件。您可以在右侧逐页内容中圈选不符合预期的部分，添加修改条例后继续让我调整。
            """.trim(),
            "已生成内容草稿",
            "待修改确认",
            FOCUS_DRAFT_READY,
            "首次大纲与逐页内容草稿",
            brief("45 分钟", "八年级三班历史课堂教学", List.of("说出虎门销烟的基础史实", "理解虎门销烟的意义", "了解与鸦片战争的关系"), "已生成首次课件大纲和逐页内容草稿，授课教师为刘昊洋，尚未生成教案和演示文件。"),
            initialDraftOutline(),
            initialDraftSlides(),
            List.of(
                new InsightMetric("当前阶段", "内容草稿", "已生成大纲与逐页内容，等待教师局部修改。"),
                new InsightMetric("文件生成", "未生成", "确认内容无误后再生成完整教案和演示文件。"),
                new InsightMetric("修改方式", "逐页圈选", "可通过右侧逐页修改功能添加修改条例。")
            ),
            false
        );
    }

    private AiGeneratedPayload revisedDraftStage(List<SelectedBlock> selectedBlocks) {
        return payload(
            """
            收到您的修改意见，我已按右侧逐页修改条例重新调整。

            下方返回的是修改后的课件大纲与逐页具体内容，仍然不生成演示文件。请继续确认内容；如果已经符合预期，再告诉我生成完整教案和演示文件。
            """.trim(),
            "已完成内容修改",
            "待最终确认",
            FOCUS_DRAFT_REVISED,
            revisionLabel(selectedBlocks),
            brief("45 分钟", "八年级三班历史课堂教学", List.of("说出虎门销烟的背景、时间、人物和经过", "理解虎门销烟的历史意义", "初步认识虎门销烟与鸦片战争的联系"), "已根据教师修改意见更新课件大纲和逐页内容，授课教师为刘昊洋，等待最终确认后生成文件。"),
            finalOutline(),
            finalSlideDrafts(),
            List.of(
                new InsightMetric("当前阶段", "修改后内容", "已返回新版大纲与逐页具体内容。"),
                new InsightMetric("文件生成", "未生成", "还未生成教案和演示文件。"),
                new InsightMetric("下一步", "等待确认", "确认内容符合预期后，可生成完整教案和演示文件。")
            ),
            false
        );
    }

    private AiGeneratedPayload finalFilesStage() {
        AiGeneratedPayload payload = payload(
            """
            好的，下面为您生成《虎门销烟》的完整教案、演示文件以及课堂互动小游戏。

            我已根据确认后的课件大纲与逐页具体内容生成三个文件：完整教案可预览或下载，演示文件可预览或下载，课堂互动小游戏也可预览或下载。
            """.trim(),
            "最终文件已生成",
            "教案、演示文件与互动游戏可下载",
            FOCUS_FINAL_FILES,
            "虎门销烟最终文件",
            brief("45 分钟", "八年级三班历史课堂教学", List.of("说出虎门销烟的背景、时间、人物和经过", "理解虎门销烟的历史意义", "认识虎门销烟与鸦片战争的联系", "通过讨论和小游戏提升课堂参与感"), "已生成刘昊洋老师用于八年级三班的完整教案和配套演示文件。"),
            finalOutline(),
            finalSlideDrafts(),
            List.of(
                new InsightMetric("教案文件", "可下载", "已绑定教师提供的完整教案文字文档。"),
                new InsightMetric("演示文件", "9 页", "可预览或下载配套演示文件。"),
                new InsightMetric("互动游戏", "可预览", "已附上虎门销烟课堂互动小游戏 HTML 文件。"),
                new InsightMetric("生成状态", "已完成", "内容确认后再生成文件的流程已完成。")
            ),
            true
        );
        payload.setLessonPlanDownloadUrl("/humen-xiaoyan-lesson-plan.docx");
        payload.setLessonPlanPreviewUrl("/humen-xiaoyan-lesson-plan-preview.html?v=word-source");
        payload.setLessonPlanFileName("虎门销烟-完整教案.docx");
        payload.setDeliverableDownloadUrl("/humen-xiaoyan.pptx");
        payload.setDeliverablePreviewUrl("/humen-xiaoyan-preview.html?v=powerpoint-export");
        payload.setDeliverableFileName("虎门销烟-课件演示文件.pptx");
        payload.setInteractiveGameDownloadUrl("/humen-opium-destruction-game.html");
        payload.setInteractiveGamePreviewUrl("/humen-opium-destruction-game.html?v=interactive-game");
        payload.setInteractiveGameFileName("虎门销烟-课堂互动小游戏.html");
        return payload;
    }

    private LessonBrief brief(String duration, String scenario, List<String> goals, String notes) {
        return new LessonBrief("虎门销烟", "初中历史", "八年级三班", duration, scenario, goals, notes);
    }

    private List<SlideOutlineItem> initialDraftOutline() {
        return List.of(
            new SlideOutlineItem(1, "封面", "呈现课题、年级和课堂基本信息。", "1 分钟", "简洁开场"),
            new SlideOutlineItem(2, "学习目标", "列出背景、经过、意义和战争关系等学习任务。", "3 分钟", "目标呈现"),
            new SlideOutlineItem(3, "导入页", "用鸦片危害问题导入虎门销烟。", "5 分钟", "问题导入"),
            new SlideOutlineItem(4, "背景页", "说明鸦片输入、白银外流和清政府禁烟决定。", "8 分钟", "史实铺垫"),
            new SlideOutlineItem(5, "人物页", "介绍林则徐到广东查禁鸦片。", "6 分钟", "人物聚焦"),
            new SlideOutlineItem(6, "经过页", "说明虎门销烟的时间、地点和基本做法。", "10 分钟", "过程梳理"),
            new SlideOutlineItem(7, "意义页", "概括虎门销烟的禁烟意义和反侵略态度。", "8 分钟", "意义讨论"),
            new SlideOutlineItem(8, "联系页", "说明虎门销烟与鸦片战争爆发之间的关系。", "5 分钟", "关系分析"),
            new SlideOutlineItem(9, "小结与作业", "归纳课堂重点并布置课后思考。", "2 分钟", "收束迁移")
        );
    }

    private List<SlideDraftCard> initialDraftSlides() {
        return List.of(
            new SlideDraftCard(1, "虎门销烟", "建立课堂主题。", List.of("副标题：八年级历史教学", "主讲人：刘昊洋", "班级：八年级三班"), "教师直接点题，引出本课主题。", "封面简洁，突出标题，不展示日期时间。"),
            new SlideDraftCard(2, "学习目标", "呈现本课学习任务。", List.of("掌握虎门销烟的背景、时间、人物和经过", "分析虎门销烟的历史意义", "了解虎门销烟与鸦片战争的关系"), "先让学生知道本课要学哪些内容。", "三条目标分点呈现。"),
            new SlideDraftCard(3, "思考：鸦片的危害", "用问题导入新课。", List.of("鸦片流入对百姓有什么危害？", "清政府应该放任鸦片泛滥吗？"), "通过提问引出中国近代史上的禁烟行动。", "问题文字居中呈现。"),
            new SlideDraftCard(4, "虎门销烟的背景", "说明虎门销烟发生原因。", List.of("鸦片输入增多，危害百姓健康", "白银外流，影响国家财政", "清政府决定禁烟"), "讲清禁烟与国家安全相关。", "背景要点用并列列表。"),
            new SlideDraftCard(5, "林则徐与禁烟", "介绍关键人物。", List.of("林则徐到广东查禁鸦片", "林则徐主张严厉禁烟", "苟利国家生死以，岂因祸福避趋之"), "用人物行动帮助学生理解责任担当。", "人物名放大，短句辅助。"),
            new SlideDraftCard(6, "虎门销烟的过程", "梳理事件经过。", List.of("时间：1839 年 6 月", "地点：广州虎门", "做法：收缴并销毁鸦片"), "强调虎门销烟是一次坚决的禁烟行动。", "用时间、地点、做法三个信息块。"),
            new SlideDraftCard(7, "虎门销烟的意义", "引导学生理解历史意义。", List.of("打击了鸦片贩卖", "体现了中国人民反抗侵略的态度", "讨论：虎门销烟体现了怎样的民族精神？"), "先概括意义，再组织讨论。", "意义点和讨论题分区展示。"),
            new SlideDraftCard(8, "虎门销烟与鸦片战争", "说明两者联系。", List.of("英国因鸦片利益受损，发动鸦片战争", "1840 年鸦片战争爆发", "禁烟是正义的"), "帮助学生初步理解战争爆发的直接借口。", "用因果箭头连接事件。"),
            new SlideDraftCard(9, "课堂小结与作业", "完成课堂总结。", List.of("小结：虎门销烟是重要的禁烟行动，与鸦片战争相关", "概括虎门销烟的背景、经过和意义", "思考禁烟与鸦片战争的关系", "谈谈对禁毒的认识"), "带学生回顾本课重点并布置作业。", "左侧小结，右侧作业。")
        );
    }

    private List<SlideOutlineItem> finalOutline() {
        return List.of(
            new SlideOutlineItem(1, "封面", "呈现课题、授课对象和课堂基本信息。", "1 分钟", "简洁开场"),
            new SlideOutlineItem(2, "学习目标", "明确本课要掌握的史实、意义和因果联系。", "3 分钟", "目标清晰"),
            new SlideOutlineItem(3, "导入设问", "用“为什么一定要禁烟”的问题引发学生判断。", "5 分钟", "问题驱动"),
            new SlideOutlineItem(4, "背景梳理", "从鸦片泛滥、白银外流、风气败坏和军力受损说明禁烟必要性。", "8 分钟", "史实铺垫"),
            new SlideOutlineItem(5, "关键人物", "突出林则徐奉命查禁鸦片、态度坚决和责任担当。", "6 分钟", "人物聚焦"),
            new SlideOutlineItem(6, "事件经过", "梳理 1839 年虎门海滩公开销烟的时间、地点、做法和过程。", "10 分钟", "结构梳理"),
            new SlideOutlineItem(7, "历史意义", "引导学生理解虎门销烟对禁烟斗争和民族精神的意义。", "8 分钟", "讨论探究"),
            new SlideOutlineItem(8, "战争联系", "说明虎门销烟与鸦片战争爆发之间的关系，辨清战争责任。", "5 分钟", "因果分析"),
            new SlideOutlineItem(9, "小结与作业", "归纳本课重点，并布置史实概括、原因解释和现实联系作业。", "2 分钟", "收束迁移")
        );
    }

    private List<SlideDraftCard> finalSlideDrafts() {
        return List.of(
            new SlideDraftCard(1, "虎门销烟", "用极简封面建立课堂主题。", List.of("副标题：八年级历史课堂教学", "主讲人：刘昊洋", "班级：八年级三班"), "教师开场直接点题：今天学习中国近代史上一场重要的禁烟行动。", "大标题居中，信息层级清楚，保留足够留白，不展示日期时间。"),
            new SlideDraftCard(2, "本课我们学什么", "让学生知道本课学习任务。", List.of("说出虎门销烟的背景、时间、人物和经过", "理解虎门销烟的历史意义", "初步认识虎门销烟与鸦片战争的联系"), "先读目标，再提醒学生本课既要记史实，也要想清楚原因和影响。", "三条目标用编号卡呈现，右侧标注 1 课时 45 分钟。"),
            new SlideDraftCard(3, "想一想：为什么一定要禁烟？", "用文字设问导入，不依赖图片。", List.of("鸦片大量流入，会带来哪些危害？", "如果你生活在当时，会支持严禁鸦片吗？", "一个国家面对严重危害人民和社会的东西，应该怎么办？"), "让学生先判断，再引出虎门销烟这场禁烟行动。", "问题区突出显示，底部放教师引导语。"),
            new SlideDraftCard(4, "虎门销烟为什么会发生", "讲清禁烟行动发生的背景。", List.of("鸦片输入越来越严重，危害百姓身体健康", "大量白银外流，影响国家财政", "社会风气败坏，军队战斗力也受到影响", "在这种情况下，清政府决定严禁鸦片"), "这一页负责打基础，最后收束到“国家安危”这个高度。", "四个原因分成并列卡片，页尾加粗强调句。"),
            new SlideDraftCard(5, "关键人物：林则徐", "突出林则徐的责任感和爱国精神。", List.of("林则徐奉命到广东查禁鸦片", "他态度坚决，主张严厉禁烟", "他不是只“喊口号”，而是真正付诸行动", "林则徐身上体现出强烈的责任感和爱国精神"), "结合“苟利国家生死以”引导学生理解人物精神。", "人物名居中放大，旁边用短标签呈现人物行动。"),
            new SlideDraftCard(6, "虎门销烟是怎样进行的", "把事件经过讲清楚。", List.of("时间：1839 年 6 月 3 日至 25 日", "地点：广州虎门海滩", "做法：收缴鸦片后，当众销毁", "过程：挖池、灌水、撒盐、投放石灰，使鸦片彻底销化"), "按时间、地点、做法、过程四个关键词带学生快速复述。", "用四个关键词信息块组织，底部强调公开、坚决、彻底。"),
            new SlideDraftCard(7, "虎门销烟有什么意义", "让学生从史实走向历史理解。", List.of("打击了鸦片贩卖活动", "表明了中国人民反对鸦片、反抗侵略的坚定态度", "展现了中华民族不屈服于外来压迫的精神", "成为中国近代史上具有标志性意义的事件"), "先讨论“为什么体现民族精神”，再用判断小游戏收束学生观点。", "四个意义点分层呈现，讨论题和小游戏提示放在页尾。"),
            new SlideDraftCard(8, "虎门销烟与鸦片战争的联系", "突破禁烟与战争关系这一难点。", List.of("虎门销烟损害了英国的鸦片利益", "英国以此为借口，发动侵略战争", "1840 年，鸦片战争爆发", "虎门销烟本身是正义行动，战争责任不在中国"), "提醒学生区分直接借口和战争根源，避免把责任归到中国。", "左右对照虎门销烟与鸦片战争，中间用因果箭头连接。"),
            new SlideDraftCard(9, "课堂小结", "完成课堂收束和课后延伸。", List.of("虎门销烟发生在民族危机加深的背景下", "林则徐领导禁烟，展现责任担当", "虎门销烟是中国人民禁烟斗争的伟大胜利", "它也与后来的鸦片战争紧密相关", "作业：概括背景、经过和意义，解释禁烟正义性，联系现实谈远离毒品"), "结尾简要联系现实：珍爱生命，远离毒品，但不偏离历史主线。", "左侧课堂小结，右侧课后作业，底部保留现实联系短句。")
        );
    }

    private List<InsightMetric> metrics(String step, String value, String detail) {
        return List.of(
            new InsightMetric("需求进度", step, detail),
            new InsightMetric("当前信息", value, "工作台会把已确认信息同步到需求引导。"),
            new InsightMetric("生成阶段", "引导中", "最终确认后先生成大纲与逐页内容。")
        );
    }

    private AiGeneratedPayload payload(
        String reply,
        String meta,
        String status,
        String focus,
        String lastRevisionLabel,
        LessonBrief lessonBrief,
        List<SlideOutlineItem> outline,
        List<SlideDraftCard> slides,
        List<InsightMetric> metrics,
        boolean finalResult
    ) {
        AiGeneratedPayload payload = new AiGeneratedPayload();
        payload.setAssistantReply(reply);
        payload.setMeta(meta);
        payload.setStatus(status);
        payload.setFocus(focus);
        payload.setLastRevisionLabel(lastRevisionLabel);
        payload.setLessonBrief(lessonBrief);
        payload.setOutline(outline);
        payload.setSlideDrafts(slides);
        payload.setMetrics(metrics);
        payload.setFinalResult(finalResult);
        return payload;
    }

    private boolean isOpeningPrompt(String prompt) {
        return prompt.contains("虎门销烟")
            && (prompt.contains("教案") || prompt.contains("课件") || prompt.contains("ppt"))
            && prompt.contains("互动");
    }

    private boolean isScriptFocus(String focus) {
        return FOCUS_ASK_DURATION.equals(focus)
            || FOCUS_ASK_CONTENT.equals(focus)
            || FOCUS_ASK_GOAL.equals(focus)
            || FOCUS_ASK_DIFFICULTY.equals(focus)
            || FOCUS_CONFIRM_REQUIREMENTS.equals(focus)
            || FOCUS_DRAFT_READY.equals(focus)
            || FOCUS_DRAFT_REVISED.equals(focus)
            || FOCUS_FINAL_FILES.equals(focus);
    }

    private boolean isDraftFocus(String focus) {
        return FOCUS_DRAFT_READY.equals(focus) || FOCUS_DRAFT_REVISED.equals(focus);
    }

    private boolean isFinalConfirmation(String prompt) {
        return prompt.contains("可以") || prompt.contains("就按这个") || prompt.contains("按这个来");
    }

    private boolean isRevisionRequest(String prompt) {
        return prompt.contains("修改")
            || prompt.contains("调整")
            || prompt.contains("不符合")
            || prompt.contains("不符")
            || prompt.contains("补充")
            || prompt.contains("改成")
            || prompt.contains("更贴合")
            || prompt.contains("更精准");
    }

    private boolean isGenerateFilesRequest(String prompt) {
        return prompt.contains("生成")
            && prompt.contains("教案")
            && (prompt.contains("ppt") || prompt.contains("课件") || prompt.contains("演示文件"));
    }

    private boolean hasSelectedRevision(List<SelectedBlock> selectedBlocks) {
        return selectedBlocks != null && !selectedBlocks.isEmpty();
    }

    private String revisionLabel(List<SelectedBlock> selectedBlocks) {
        if (selectedBlocks == null || selectedBlocks.isEmpty()) {
            return "按修改意见更新后的大纲与逐页内容";
        }
        if (selectedBlocks.size() == 1 && StringUtils.hasText(selectedBlocks.get(0).getLabel())) {
            return "已修改：" + selectedBlocks.get(0).getLabel();
        }
        return "已修改 " + selectedBlocks.size() + " 个逐页内容项";
    }

    private String normalize(String value) {
        return StringUtils.hasText(value)
            ? value.toLowerCase().replaceAll("\\s+", "")
            : "";
    }

    private String nullSafe(String value) {
        return value == null ? "" : value;
    }
}
