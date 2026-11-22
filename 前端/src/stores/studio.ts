import { computed, ref, shallowReactive, shallowRef, watch } from 'vue';
import { defineStore } from 'pinia';

import {
  batchDeleteDecks,
  createDeck,
  getDeck,
  listRecentDecks,
  listTemplates,
  recordDeckExport,
  sendDeckMessage,
  uploadFile,
  type DeckSnapshotResponse,
} from '@/api/backend';
import type {
  ChatArtifact,
  ComposerAttachment,
  ChatMessage,
  ChatSectionNavItem,
  ComposerSelection,
  InsightMetric,
  LessonBrief,
  RecentDeck,
  SlideDraftCard,
  SlideOutlineItem,
  TemplateTheme,
} from '@/types/studio';
import { useSessionStore } from '@/stores/session';

const outlineAnchorId = 'outline-current';
const slidesAnchorId = 'slides-current';
const revisionAnchorId = 'revision-latest';
const deliverableAnchorId = 'deliverable-current';

type SlideSelectionField = 'objective' | 'bullet' | 'narration' | 'visual';

interface SelectionUpdateResult {
  changedOutlineIds: number[];
  changedSlideIds: number[];
  targetLabel: string;
  changes: string[];
}

interface HydrateSnapshotOptions {
  moveRecentToTop?: boolean;
}

interface ComposerState {
  draft: string;
  attachments: ComposerAttachment[];
  selections: ComposerSelection[];
  files: Map<string, File>;
  pendingMessage: ChatMessage | null;
  sendError: string;
}

function createComposerState() {
  return shallowReactive<ComposerState>({
    draft: '',
    attachments: [],
    selections: [],
    files: new Map(),
    pendingMessage: null,
    sendError: '',
  });
}

interface RequirementPair {
  label: string;
  value: string;
}

interface DeliverablePreviewSource {
  previewUrl: string;
  title: string;
  downloadUrl?: string;
  fileName?: string;
  format?: 'pptx' | 'docx' | 'html';
}

function releaseComposerAttachment(attachment: ComposerAttachment) {
  if (attachment.previewUrl) {
    URL.revokeObjectURL(attachment.previewUrl);
  }
}

function releaseMessageAttachments(messageList: ChatMessage[]) {
  for (const message of messageList) {
    for (const attachment of message.attachments ?? []) {
      releaseComposerAttachment(attachment);
    }
  }
}

function formatAttachmentSize(size: number) {
  if (size >= 1024 * 1024) {
    return `${(size / (1024 * 1024)).toFixed(1)} 兆字节`;
  }

  if (size >= 1024) {
    return `${Math.round(size / 1024)} 千字节`;
  }

  return `${size} 字节`;
}

function sanitizeDownloadFilename(value: string) {
  return value
    .trim()
    .replace(/[<>:"/\\|?*\u0000-\u001F]/g, '-')
    .replace(/\s+/g, ' ')
    .slice(0, 48);
}

function formatDownloadTimestamp(date = new Date()) {
  const parts = [
    date.getFullYear(),
    String(date.getMonth() + 1).padStart(2, '0'),
    String(date.getDate()).padStart(2, '0'),
    String(date.getHours()).padStart(2, '0'),
    String(date.getMinutes()).padStart(2, '0'),
  ];

  return `${parts[0]}${parts[1]}${parts[2]}-${parts[3]}${parts[4]}`;
}

function normalizeDownloadFileName(value: string) {
  const extensionMatch = value.match(/\.(pptx|docx|html)$/i);
  const extension = extensionMatch?.[1]?.toLowerCase() ?? 'pptx';
  const withoutExtension = value.replace(/\.(pptx|docx|html)$/i, '').trim();
  const fallback =
    extension === 'docx'
      ? '完整教案'
      : extension === 'html'
        ? '课堂互动小游戏'
        : '课件演示文件';
  return `${sanitizeDownloadFilename(withoutExtension) || fallback}.${extension}`;
}

function triggerStaticDownload(downloadUrl: string, fileName: string) {
  const link = document.createElement('a');
  link.href = downloadUrl;
  link.download = normalizeDownloadFileName(fileName);
  document.body.appendChild(link);
  link.click();
  link.remove();
}

function formatReadableTime(date = new Date()) {
  return new Intl.DateTimeFormat('zh-CN', {
    hour: '2-digit',
    minute: '2-digit',
  }).format(date);
}

function inferAttachmentKind(file: File): ComposerAttachment['kind'] {
  if (file.type.startsWith('image/')) {
    return 'image';
  }

  if (
    /pdf|word|powerpoint|presentation|excel|spreadsheet|text|markdown|json|csv/.test(file.type) ||
    /\.(pdf|doc|docx|ppt|pptx|xls|xlsx|txt|md|csv|json)$/i.test(file.name)
  ) {
    return 'document';
  }

  return 'other';
}

function createComposerAttachment(file: File): ComposerAttachment {
  return {
    id: `${file.name}-${file.size}-${file.lastModified}`,
    name: file.name,
    sizeLabel: formatAttachmentSize(file.size),
    mimeType: file.type || 'application/octet-stream',
    kind: inferAttachmentKind(file),
    previewUrl: URL.createObjectURL(file),
  };
}

const conciseReplacements: Array<[string, string]> = [
  ['明确指出', '点明'],
  ['在这里对应', '对应'],
  ['做统一颜色标记', '统一标色'],
  ['避免学生把', '避免把'],
  ['公式旁边只保留一个', '公式旁只留'],
  ['不要堆积解释文字', '不堆解释'],
  ['通过', '用'],
  ['然后', '再'],
];

function normalizeSelectionText(text: string) {
  return text.replace(/\s+/g, ' ').trim();
}

function ensureSentence(text: string) {
  const normalized = normalizeSelectionText(text).replace(/[。；.!?]+$/u, '');

  return normalized ? `${normalized}。` : '';
}

function compressSelectionText(text: string) {
  const compact = conciseReplacements.reduce(
    (currentText, [from, to]) => currentText.split(from).join(to),
    normalizeSelectionText(text),
  );

  return ensureSentence(compact);
}

function extractSelectionFocus(text: string) {
  const quotedParts = [...text.matchAll(/“([^”]+)”/g)].map((match) => `“${match[1]}”`);

  if (quotedParts.length) {
    return quotedParts.join('和');
  }

  return text.split(/[，。；：]/u)[0]?.trim() || '当前重点';
}

function getPromptIntent(prompt: string) {
  return {
    wantsConcise: /精简|简洁|压缩|更短|简短|收一收|少一点/.test(prompt),
    wantsClear: /明确|清楚|清晰|说清|讲清/.test(prompt),
    wantsInteractive: /互动|提问|追问|参与/.test(prompt),
    wantsSpoken: /口语|老师说|讲述|讲稿|旁白/.test(prompt),
    wantsVisual: /视觉|版式|布局|排版|投屏|醒目|重点/.test(prompt),
  };
}

function summarizeSelectionIntent(prompt: string, selection: ComposerSelection) {
  const instruction = selection.instruction?.trim();

  if (instruction) {
    return `已按补充要求「${instruction.length > 16 ? `${instruction.slice(0, 16)}…` : instruction}」定向改写`;
  }

  const intent = getPromptIntent(prompt);

  if (intent.wantsInteractive) {
    return '已补成先判断再追问的互动表达';
  }

  if (selection.kind === 'slide-visual' || intent.wantsVisual) {
    return intent.wantsConcise ? '已收束版式说明，投屏重点更集中' : '已把版式说明改得更聚焦';
  }

  if (selection.kind === 'slide-narration' || intent.wantsSpoken) {
    return '已改成更适合教师口播的讲述提示';
  }

  if (intent.wantsClear) {
    return '已改成更明确的短句';
  }

  if (intent.wantsConcise) {
    return '已压缩成更适合投屏的表达';
  }

  return '已按当前指令重写为更聚焦的表达';
}

function rewriteSelectionFromInstruction(selection: ComposerSelection, instruction: string) {
  const normalized = ensureSentence(instruction);

  if (selection.kind === 'slide-narration' && !/教师|学生|提问|追问|复述/u.test(instruction)) {
    return ensureSentence(`教师按这个方向引导：${instruction}`);
  }

  if (selection.kind === 'slide-visual' && !/版式|布局|排版|标注|高亮|颜色|居中|两列/u.test(instruction)) {
    return ensureSentence(`版式调整为：${instruction}`);
  }

  if (/^改成|^保留|^删掉|^删除|^增加|^补充|^强调|^突出|^压缩|^拆成/u.test(instruction)) {
    return normalized;
  }

  if (selection.kind === 'outline-summary') {
    return ensureSentence(`本页结构改为：${instruction}`);
  }

  return ensureSentence(`这一项改为：${instruction}`);
}

function rewriteSelectedText(selection: ComposerSelection, prompt: string) {
  const instruction = selection.instruction?.trim();

  if (instruction) {
    return rewriteSelectionFromInstruction(selection, instruction);
  }

  const intent = getPromptIntent(prompt);

  if (selection.kind === 'slide-narration') {
    if (intent.wantsSpoken || intent.wantsInteractive) {
      return '先请学生说判断理由，再追问关键对应关系，最后用一句话收束。';
    }

    if (intent.wantsClear) {
      return '教师先点明关键对应，再停顿让学生复述“为什么这样算”。';
    }

    return '教师先请学生观察，再用一句追问把结论收紧。';
  }

  if (selection.kind === 'slide-visual') {
    if (intent.wantsVisual || intent.wantsClear) {
      return '版式改为中心重点 + 两侧辅助说明，用统一颜色标出关键对应关系。';
    }

    if (intent.wantsConcise) {
      return '版面只留主结论，其余说明收成辅助标签。';
    }

    return '版式更聚焦，把主公式放中间，其余信息压成辅助标注。';
  }

  if (intent.wantsInteractive) {
    return ensureSentence(`先让学生判断${extractSelectionFocus(selection.text)}和本页重点的关系，再追问理由`);
  }

  const compactText = compressSelectionText(selection.text);

  if (intent.wantsClear) {
    return ensureSentence(compactText.replace('点明', '直接点明').replace('对应', '一一对应'));
  }

  if (intent.wantsVisual) {
    return ensureSentence(compactText.replace('统一标色', '用统一高亮色标出').replace('只留', '只突出'));
  }

  return compactText;
}

function buildSelectionPrompt(prompt: string, selection: ComposerSelection) {
  const instruction = selection.instruction?.trim();

  if (!instruction) {
    return prompt;
  }

  return [prompt, instruction].filter(Boolean).join('\n');
}

function createOutlineSelection(item: SlideOutlineItem): ComposerSelection {
  return {
    id: `outline-${item.id}-summary`,
    anchorId: `outline-item-${item.id}`,
    label: `大纲第 ${item.id} 页`,
    text: item.summary,
    kind: 'outline-summary',
    slideId: item.id,
  };
}

function createSlideSelection(
  slide: SlideDraftCard,
  field: SlideSelectionField,
  text: string,
  itemIndex?: number,
): ComposerSelection {
  const label =
    field === 'objective'
      ? `第 ${slide.id} 页 · 页面目标`
      : field === 'bullet'
        ? `第 ${slide.id} 页 · 页面内容 ${String((itemIndex ?? 0) + 1).padStart(2, '0')}`
        : field === 'narration'
          ? `第 ${slide.id} 页 · 讲述提示`
          : `第 ${slide.id} 页 · 视觉提示`;

  return {
    id: `slide-${slide.id}-${field}${typeof itemIndex === 'number' ? `-${itemIndex}` : ''}`,
    anchorId: `slide-${slide.id}`,
    label,
    text,
    kind:
      field === 'objective'
        ? 'slide-objective'
        : field === 'bullet'
          ? 'slide-bullet'
          : field === 'narration'
            ? 'slide-narration'
            : 'slide-visual',
    slideId: slide.id,
    itemIndex,
  };
}

const createOutlineArtifact = (
  items: SlideOutlineItem[],
  title = '课件大纲',
  description = '以下结构会直接作为聊天内的课件骨架，你可以继续按页要求我局部重写。',
): ChatArtifact => ({
  kind: 'outline',
  anchorId: outlineAnchorId,
  title,
  description,
  items: items.map((item) => ({ ...item })),
});

const createSlidesArtifact = (
  slides: SlideDraftCard[],
  title = '逐页内容草稿',
  description = '以下先展示最关键的页面内容，后续任何补充或重写都继续叠加在这条聊天流里。',
): ChatArtifact => ({
  kind: 'slides',
  anchorId: slidesAnchorId,
  title,
  description,
  slides: slides.map((slide) => ({
    ...slide,
    bullets: [...slide.bullets],
  })),
});

const createRevisionArtifact = (
  target: string,
  changes: string[],
  description = '本轮局部修改已经同步进聊天结果，你可以直接继续指出要改哪一页。',
  title = '局部修改结果',
): ChatArtifact => ({
  kind: 'revision',
  anchorId: revisionAnchorId,
  title,
  description,
  target,
  changes: [...changes],
});

const initialBrief = (): LessonBrief => ({
  title: '新课件',
  subject: '待填写学科',
  grade: '待填写学段',
  duration: '40 分钟',
  scenario: '教学共创',
  goals: [
    '先明确课程目标与学情，再生成课件结构',
    '准备可继续修改的逐页内容草稿',
    '保留局部改稿、资料上传和课件导出的空间',
  ],
  notes:
    '这是新建课件的初始状态，请在聊天框输入课程主题后继续生成。',
});

const initialOutline = (): SlideOutlineItem[] => [
  {
    id: 1,
    title: '封面与课堂问题',
    summary: '用一个校园花坛情境切入，快速抛出“面积怎么求”的问题。',
    duration: '2 分钟',
    tone: '干净开场',
  },
  {
    id: 2,
    title: '旧知唤醒',
    summary: '回顾长方形面积，为“转化”做铺垫，并设置口头快问快答。',
    duration: '3 分钟',
    tone: '轻互动',
  },
  {
    id: 3,
    title: '猜想与观察',
    summary: '展示不同形状的平行四边形，请学生猜测面积与哪些量有关。',
    duration: '4 分钟',
    tone: '启发式',
  },
  {
    id: 4,
    title: '动手剪拼',
    summary: '用连续动画说明剪拼过程，把平行四边形转化成长方形。',
    duration: '5 分钟',
    tone: '核心探究',
  },
  {
    id: 5,
    title: '公式生成',
    summary: '强调底与高的对应关系，用颜色标记帮助理解公式来源。',
    duration: '4 分钟',
    tone: '重点强化',
  },
  {
    id: 6,
    title: '课堂练习',
    summary: '安排 2 道层级练习和 1 道判断题，便于现场追问。',
    duration: '6 分钟',
    tone: '互动练习',
  },
  {
    id: 7,
    title: '总结与迁移',
    summary: '归纳转化思想，并引出三角形面积学习的预告。',
    duration: '3 分钟',
    tone: '收束提升',
  },
];

const initialSlideDrafts = (): SlideDraftCard[] => [
  {
    id: 1,
    title: '封面与课堂问题',
    objective: '用一个生活化情境把学生带进“面积怎么求”的核心问题。',
    bullets: [
      '标题只保留“平行四边形面积”与课时信息，避免封面信息过载。',
      '主画面展示校园花坛或操场示意图，并用一句问题引导学生观察。',
      '教师开场只做 20 秒铺垫，马上把注意力导向面积计算。',
    ],
    narration: '老师先用花坛情境唤起经验，再追问“这个图形和长方形有什么关系”。',
    visual: '封面采用大留白与单图构图，问题句高对比置于右下区域。',
  },
  {
    id: 2,
    title: '旧知唤醒',
    objective: '快速调动学生对长方形面积的已有经验，为后面的转化做准备。',
    bullets: [
      '先出一题长方形面积口答题，让学生用旧知快速进入状态。',
      '再追问“如果图形变斜了，哪些量还重要”，自然引向平行四边形。',
      '本页不展开新知，只负责把熟悉经验拉出来。',
    ],
    narration: '这里节奏要快，目标不是讲长方形，而是借旧知把学生带到“底和高”的关注点上。',
    visual: '采用左右双卡片布局，左侧旧知回顾，右侧问题过渡。',
  },
  {
    id: 3,
    title: '猜想与观察',
    objective: '让学生先形成自己的判断，再进入探究过程。',
    bullets: [
      '展示 2 到 3 个不同形状的平行四边形，让学生先猜面积和哪些量有关。',
      '鼓励学生说出“边长”“底”“高”等不同猜想，为后续辨析做铺垫。',
      '用一句提示语提醒学生：先观察，再下结论。',
    ],
    narration: '老师不要急着纠正，先收集学生猜想，再用探究页逐步验证。',
    visual: '用并列图形与简短标签呈现不同猜想，页面中部留提问空间。',
  },
  {
    id: 4,
    title: '动手剪拼',
    objective: '把转化过程讲清楚，让学生真正理解公式不是记出来的。',
    bullets: [
      '用 3 步动画展示剪下、平移、拼成长方形的过程。',
      '用同色高亮标出“底不变、高不变”的对应关系。',
      '页面下方预留教师板书区，现场写出“转化前后面积不变”。',
    ],
    narration: '这里建议停顿让学生先说，再由老师补足“为什么可以转化”的关键句。',
    visual: '用左右对照版式呈现原图与转化后图形，中间保留动画路径。',
  },
  {
    id: 5,
    title: '公式生成',
    objective: '把公式从转化结果里自然推导出来，而不是直接给结论。',
    bullets: [
      '明确指出“长方形面积 = 长 × 宽”在这里对应“底 × 高”。',
      '把“底”和“高”做统一颜色标记，避免学生把斜边误认成高。',
      '公式旁边只保留一个简短结论，不要堆积解释文字。',
    ],
    narration: '这一页是全课最关键的收束点，老师要把“为什么是底乘高”说得足够清楚。',
    visual: '采用中心公式 + 两侧对应标注的布局，保证投屏时一眼能抓到重点。',
  },
  {
    id: 6,
    title: '课堂练习',
    objective: '通过追问式练习让学生把公式真正说出来、用出来。',
    bullets: [
      '第一题做基础代入，第二题做高与斜边辨析，第三题做判断纠错。',
      '每题只保留必要条件，答案区延后出现，方便教师追问。',
      '在页脚加入“请说明你为什么这样算”的提示语。',
    ],
    narration: '先让学生独立判断，再点两位同学说思路，最后用一行结论收束错因。',
    visual: '采用上下分层卡片布局，上半区放题目，下半区留给板书与学生回答。',
  },
  {
    id: 7,
    title: '总结与迁移',
    objective: '把这节课的转化思想沉淀下来，并自然衔接下一课。',
    bullets: [
      '用一句话收束“把新图形变成熟悉图形”的核心方法。',
      '回看底、高、面积之间的关系，让学生口头复述公式。',
      '页尾抛出“三角形面积和今天有什么联系”的预告问题。',
    ],
    narration: '总结不要重复整节课内容，只抓住“转化思想”和“底高对应”两个关键词。',
    visual: '采用大标题加两列总结卡片，底部留一个轻量预告条。',
  },
];

const initialTemplates = (): TemplateTheme[] => [
  {
    id: 'ink',
    name: '雅墨课堂',
    category: '公开课',
    description: '低饱和米白底配深墨标题，适合正式授课与评审场景。',
    accent: '#151515',
    preview: 'linear-gradient(135deg, rgba(255,255,255,0.98), rgba(233,230,222,0.9))',
    tags: ['克制', '学术感', '投屏友好'],
  },
  {
    id: 'mist',
    name: '晨雾实验室',
    category: '探究课',
    description: '加入清透灰绿层次，适合科学、信息技术等探索型课程。',
    accent: '#21453d',
    preview: 'linear-gradient(135deg, rgba(246,250,248,0.98), rgba(210,224,220,0.95))',
    tags: ['理性', '轻科技', '实验感'],
  },
  {
    id: 'atlas',
    name: '星图启发',
    category: '培训课',
    description: '冷静蓝灰配信息面板，适合教师培训、校本研修与分享。',
    accent: '#20364f',
    preview: 'linear-gradient(135deg, rgba(248,250,252,0.98), rgba(205,216,228,0.95))',
    tags: ['结构化', '专业', '信息密度高'],
  },
  {
    id: 'amber',
    name: '暖杏复盘',
    category: '复习课',
    description: '浅杏与奶油白构建温和节奏，适合复习梳理和答疑课。',
    accent: '#6c4d2d',
    preview: 'linear-gradient(135deg, rgba(255,250,244,0.99), rgba(237,219,198,0.95))',
    tags: ['亲和', '复盘', '低压力'],
  },
];

const initialMetrics = (): InsightMetric[] => [
  {
    label: '首版生成',
    value: '03:24',
    detail: '从课程描述到 12 页结构',
  },
  {
    label: '互动节点',
    value: '3 个',
    detail: '已嵌入提问、判断、练习',
  },
  {
    label: '模板适配度',
    value: '92%',
    detail: '适合公开课投屏与讲解节奏',
  },
];

const initialRecentDecks = (): RecentDeck[] => [
  {
    id: 'deck-math',
    title: '平行四边形面积',
    subject: '小学数学',
    status: '可直接演示',
    updatedAt: '2 分钟前',
    slides: '12 页',
    focus: '公开课互动增强',
  },
  {
    id: 'deck-history',
    title: '辛亥革命导学课',
    subject: '初中历史',
    status: '待补图片素材',
    updatedAt: '今天 09:20',
    slides: '15 页',
    focus: '时间线与人物关系',
  },
  {
    id: 'deck-physics',
    title: '光的反射实验',
    subject: '初中物理',
    status: '需压缩文字',
    updatedAt: '昨天',
    slides: '10 页',
    focus: '实验步骤可视化',
  },
];

const buildSeedMessages = (
  brief: LessonBrief,
  outline: SlideOutlineItem[],
  slideDrafts: SlideDraftCard[],
): ChatMessage[] => [
  {
    id: 1,
    role: 'assistant',
    text: `你好，我已经根据这节《${brief.title}》整理出课堂重点。你可以直接在这条对话里看大纲、逐页内容和每次局部修改。`,
    meta: '刚刚',
  },
  {
    id: 2,
    role: 'user',
    text: '先给我一个适合公开课的结构，学生是五年级，课堂要有互动。',
    meta: '刚刚',
  },
  {
    id: 3,
    role: 'assistant',
    text: '可以。我先把当前的大纲直接嵌进聊天里，后续你指出哪一页要改，我就沿着这条对话继续追加结果。',
    meta: '已插入大纲',
    artifacts: [createOutlineArtifact(outline)],
  },
  {
    id: 4,
    role: 'assistant',
    text: '下面是最关键的逐页内容，以及我先替你做的一轮公开课优化。右侧只保留结构导航，方便你随时跳到对应位置。',
    meta: '已插入逐页草稿',
    artifacts: [
      createSlidesArtifact(slideDrafts),
      createRevisionArtifact('公开课互动增强', [
        '导入页加入“先猜再说理由”的提问动作',
        '探究页补上板书停顿与学生回答预留',
        '练习页改成“观察 - 判断 - 追问”三段式互动',
      ]),
    ],
  },
];

export const useStudioStore = defineStore('studio', () => {
  const session = useSessionStore();
  const lessonBrief = ref<LessonBrief>(initialBrief());
  const outline = ref<SlideOutlineItem[]>([]);
  const slideDrafts = ref<SlideDraftCard[]>([]);
  const templates = ref<TemplateTheme[]>(initialTemplates());
  const metrics = ref<InsightMetric[]>(initialMetrics());
  const recentDecks = ref<RecentDeck[]>(initialRecentDecks());
  const activeTemplateId = ref('ink');
  const selectedDeckId = ref<string | null>(null);
  const selectedPreviewSlideId = ref<number | null>(null);
  const deliverablePreviewSource = ref<DeliverablePreviewSource | null>(null);
  const isPreviewCanvasOpen = ref(false);
  const isSidebarCollapsed = ref(false);
  const isInspectorCollapsed = ref(false);
  const canPreviewDeck = ref(false);
  const composer = shallowRef(createComposerState());
  const deckComposers = new Map<string, ComposerState>();
  const deletingDeckIds = new Set<string>();
  const guestThinking = ref(false);
  const pendingMessage = computed(() => composer.value.pendingMessage);
  const sendError = computed(() => composer.value.sendError);
  const isThinking = computed(() => Boolean(pendingMessage.value) || guestThinking.value);
  const composerDraft = computed({
    get: () => composer.value.draft,
    set: (draft: string) => { composer.value.draft = draft; },
  });
  const composerAttachments = computed({
    get: () => composer.value.attachments,
    set: (attachments: ComposerAttachment[]) => { composer.value.attachments = attachments; },
  });
  const composerSelections = computed({
    get: () => composer.value.selections,
    set: (selections: ComposerSelection[]) => { composer.value.selections = selections; },
  });
  const messages = ref<ChatMessage[]>([]);
  const isBootstrapping = ref(false);
  const loadingDeckId = ref<string | null>(null);
  const isExporting = ref(false);
  const canExportDraft = computed(() => session.isAuthenticated && slideDrafts.value.length > 0);
  const backendError = ref('');
  let deckLoadVersion = 0;
  let sessionVersion = 0;
  const focusAnchorId = ref(outlineAnchorId);
  const focusRequestKey = ref(0);
  const focusComposerSelectionId = ref<string | null>(null);
  const focusComposerSelectionRequestKey = ref(0);
  const quickPrompts = [
    '按公开课节奏扩成 12 页',
    '把练习题改成更有互动感',
    '压缩文字，增强投屏可读性',
    '只重写第 4 页探究过程',
  ];

  const activeTemplate = computed(
    () => templates.value.find((template) => template.id === activeTemplateId.value) ?? templates.value[0],
  );

  const conversationCount = computed(() => messages.value.length);
  const hasStartedConversation = computed(() => messages.value.length > 0);
  const hasDeckStructure = computed(
    () =>
      slideDrafts.value.length > 0 ||
      messages.value.some((message) => message.artifacts?.some((artifact) => ['outline', 'slides', 'revision'].includes(artifact.kind))),
  );

  const latestRevisionLabel = computed(() => {
    const assistantMessages = [...messages.value].reverse();

    for (const message of assistantMessages) {
      const artifact = message.artifacts?.find((item) => item.kind === 'revision');

      if (artifact && artifact.kind === 'revision') {
        return artifact.target;
      }
    }

    return '最近一次调整';
  });

  const chatSections = computed<ChatSectionNavItem[]>(() => [
    {
      id: outlineAnchorId,
      label: '大纲总览',
      meta: `${outline.value.length} 页结构`,
    },
    {
      id: slidesAnchorId,
      label: '逐页内容',
      meta: `${slideDrafts.value.length} 个重点页`,
    },
    {
      id: revisionAnchorId,
      label: '局部修改',
      meta: latestRevisionLabel.value,
    },
  ]);

  const slideNavigation = computed<ChatSectionNavItem[]>(() =>
    outline.value.map((item) => ({
      id: `slide-${item.id}`,
      label: `${item.id}. ${item.title}`,
      meta: item.duration,
    })),
  );

  const previewSlide = computed(
    () => slideDrafts.value.find((slide) => slide.id === selectedPreviewSlideId.value) ?? slideDrafts.value[0] ?? null,
  );

  function upsertRecentDeck(deck: RecentDeck, moveToTop = false) {
    const existingIndex = recentDecks.value.findIndex((item) => item.id === deck.id);

    if (moveToTop || existingIndex === -1) {
      recentDecks.value = [
        deck,
        ...recentDecks.value.filter((item) => item.id !== deck.id),
      ];
      return;
    }

    recentDecks.value = recentDecks.value.map((item) => (item.id === deck.id ? deck : item));
  }

  function hydrateSnapshot(snapshot: DeckSnapshotResponse, options: HydrateSnapshotOptions = {}) {
    lessonBrief.value = snapshot.lessonBrief;
    outline.value = snapshot.outline ?? [];
    slideDrafts.value = snapshot.slideDrafts ?? [];
    metrics.value = snapshot.metrics ?? [];
    messages.value = snapshot.messages ?? [];
    activeTemplateId.value = snapshot.activeTemplateId || activeTemplateId.value;
    canPreviewDeck.value = slideDrafts.value.length > 0;

    if (snapshot.recentDeckItem) {
      upsertRecentDeck(snapshot.recentDeckItem, options.moveRecentToTop);
    }

    syncPreviewSelection(slideDrafts.value[0]?.id ?? null);
    focusAnchor(outlineAnchorId);
  }

  function clearAttachments(target: ComposerState, revokePreviewUrls = true) {
    if (revokePreviewUrls) {
      target.attachments.forEach(releaseComposerAttachment);
    }
    target.attachments = [];
    target.files.clear();
  }

  function switchComposer(deckId: string | null) {
    const previousDeckId = selectedDeckId.value;
    const previous = composer.value;
    if (previousDeckId) {
      if (previous.draft || previous.attachments.length || previous.selections.length || previous.pendingMessage || previous.sendError) {
        deckComposers.set(previousDeckId, previous);
      } else {
        deckComposers.delete(previousDeckId);
      }
    } else if (!previous.pendingMessage) {
      clearAttachments(previous);
    }

    composer.value = (deckId && deckComposers.get(deckId)) || createComposerState();
    selectedDeckId.value = deckId;
    focusComposerSelectionId.value = null;
    guestThinking.value = false;
    closePreviewCanvas();
  }

  function invalidateDeckLoad() {
    deckLoadVersion += 1;
    loadingDeckId.value = null;
  }

  function activateDeck(snapshot: DeckSnapshotResponse, options: HydrateSnapshotOptions = {}) {
    const deckId = snapshot.recentDeckItem.id;
    if (selectedDeckId.value !== deckId) {
      releaseMessageAttachments(messages.value);
      switchComposer(deckId);
    }
    hydrateSnapshot(snapshot, options);
  }

  function prepareBlankWorkspace() {
    invalidateDeckLoad();
    switchComposer(null);
    lessonBrief.value = initialBrief();
    outline.value = [];
    slideDrafts.value = [];
    metrics.value = initialMetrics();
    activeTemplateId.value = 'ink';
    canPreviewDeck.value = false;
    releaseMessageAttachments(messages.value);
    messages.value = [];
    syncPreviewSelection(null);
    focusAnchor(outlineAnchorId);
  }

  watch(() => session.isAuthenticated, (authenticated) => {
    if (authenticated) {
      return;
    }

    sessionVersion += 1;
    isBootstrapping.value = false;
    backendError.value = '';
    prepareBlankWorkspace();
    deckComposers.forEach((draft) => clearAttachments(draft));
    deckComposers.clear();
    deletingDeckIds.clear();
    recentDecks.value = initialRecentDecks();
  }, { flush: 'sync' });

  async function refreshTemplates() {
    if (!session.isAuthenticated) {
      return;
    }

    const account = sessionVersion;
    try {
      const nextTemplates = await listTemplates();
      if (account === sessionVersion && nextTemplates.length) {
        templates.value = nextTemplates;
      }
    } catch (error) {
      if (account === sessionVersion) {
        backendError.value = error instanceof Error ? error.message : '模板加载失败';
      }
    }
  }

  async function refreshRecentDecks() {
    if (!session.isAuthenticated) {
      return;
    }

    try {
      recentDecks.value = await listRecentDecks();
    } catch (error) {
      backendError.value = error instanceof Error ? error.message : '最近课件加载失败';
    }
  }

  async function initializeWorkspace() {
    if (!session.isAuthenticated || isBootstrapping.value) {
      return;
    }

    const account = sessionVersion;
    const navigation = deckLoadVersion;
    isBootstrapping.value = true;
    backendError.value = '';
    try {
      await refreshTemplates();
      if (account !== sessionVersion) {
        return;
      }
      const decks = await listRecentDecks();
      if (account !== sessionVersion) {
        return;
      }
      recentDecks.value = decks;
      if (navigation === deckLoadVersion) {
        const deckId = selectedDeckId.value ?? decks[0]?.id;
        if (deckId) {
          await selectDeck(deckId);
        }
      }
    } catch (error) {
      if (account === sessionVersion) {
        backendError.value = error instanceof Error ? error.message : '工作台连接后端失败';
      }
    } finally {
      if (account === sessionVersion) {
        isBootstrapping.value = false;
      }
    }
  }

  function createDeliverableArtifact(
    sourceLabel: string,
    description = '已生成一份可预览、可下载的演示文件。',
  ): ChatArtifact {
    const fileBaseName = lessonBrief.value.title.trim() || '未命名课件';

    return {
      kind: 'deliverable',
      anchorId: deliverableAnchorId,
      title: '课件文件',
      description,
      fileName: `${fileBaseName}-课件草稿.pptx`,
      format: 'pptx',
      slideCount: slideDrafts.value.length,
      updatedAt: `${formatReadableTime()} 生成`,
      sourceLabel,
    };
  }

  function syncPreviewSelection(preferredId = selectedPreviewSlideId.value) {
    if (preferredId != null && slideDrafts.value.some((slide) => slide.id === preferredId)) {
      selectedPreviewSlideId.value = preferredId;
      return;
    }

    selectedPreviewSlideId.value = slideDrafts.value[0]?.id ?? null;
  }

  function toggleComposerSelection(selection: ComposerSelection) {
    const existingSelection = composerSelections.value.find((item) => item.id === selection.id);

    if (existingSelection) {
      focusComposerSelection(existingSelection.id);
      return;
    }

    composerSelections.value = [...composerSelections.value, {
      ...selection,
      instruction: selection.instruction ?? '',
      instructionConfirmed: Boolean(selection.instruction?.trim() && selection.instructionConfirmed),
    }];

    focusComposerSelection(selection.id);
  }

  function toggleSidebarCollapsed() {
    isSidebarCollapsed.value = !isSidebarCollapsed.value;
  }

  function toggleInspectorCollapsed() {
    isInspectorCollapsed.value = !isInspectorCollapsed.value;
  }

  function addComposerAttachments(files: FileList | File[]) {
    const nextAttachments = Array.from(files)
      .map((file) => {
        const attachment = createComposerAttachment(file);
        composer.value.files.set(attachment.id, file);
        return attachment;
      })
      .filter((attachment) => !composerAttachments.value.some((item) => item.id === attachment.id));

    if (!nextAttachments.length) {
      return;
    }

    composerAttachments.value = [...composerAttachments.value, ...nextAttachments];
  }

  function removeComposerAttachment(attachmentId: string) {
    const attachment = composerAttachments.value.find((item) => item.id === attachmentId);

    if (attachment) {
      releaseComposerAttachment(attachment);
    }

    composer.value.files.delete(attachmentId);
    composerAttachments.value = composerAttachments.value.filter((item) => item.id !== attachmentId);
  }

  function clearComposerAttachments(revokePreviewUrls = true) {
    clearAttachments(composer.value, revokePreviewUrls);
  }

  function removeComposerSelection(selectionId: string) {
    composerSelections.value = composerSelections.value.filter((item) => item.id !== selectionId);

    if (focusComposerSelectionId.value === selectionId) {
      focusComposerSelectionId.value = null;
    }
  }

  function updateComposerSelectionInstruction(selectionId: string, instruction: string) {
    composerSelections.value = composerSelections.value.map((item) =>
      item.id === selectionId
        ? {
            ...item,
            instruction,
            instructionConfirmed: item.instruction === instruction ? item.instructionConfirmed : false,
          }
        : item,
    );
  }

  function confirmComposerSelectionInstruction(selectionId: string) {
    composerSelections.value = composerSelections.value.map((item) => {
      if (item.id !== selectionId) {
        return item;
      }

      const instruction = item.instruction?.trim() ?? '';

      return {
        ...item,
        instruction,
        instructionConfirmed: Boolean(instruction),
      };
    });
  }

  function confirmFilledComposerSelections() {
    composerSelections.value = composerSelections.value.map((item) => {
      const instruction = item.instruction?.trim() ?? '';

      if (!instruction) {
        return {
          ...item,
          instruction: '',
          instructionConfirmed: false,
        };
      }

      return {
        ...item,
        instruction,
        instructionConfirmed: true,
      };
    });
  }

  function clearComposerSelections() {
    composerSelections.value = [];
    focusComposerSelectionId.value = null;
  }

  function focusAnchor(anchorId: string) {
    focusAnchorId.value = anchorId;
    focusRequestKey.value += 1;

    const slideMatch = /^slide-(\d+)$/.exec(anchorId);

    if (slideMatch) {
      syncPreviewSelection(Number(slideMatch[1]));
      return;
    }

    if (anchorId === slidesAnchorId) {
      syncPreviewSelection(slideDrafts.value[0]?.id ?? null);
    }
  }

  function focusComposerSelection(selectionId: string) {
    const selection = composerSelections.value.find((item) => item.id === selectionId);

    if (!selection) {
      return;
    }

    if (isInspectorCollapsed.value) {
      isInspectorCollapsed.value = false;
    }

    focusAnchor(selection.anchorId);
    focusComposerSelectionId.value = selectionId;
    focusComposerSelectionRequestKey.value += 1;
  }

  function chooseTemplate(templateId: string) {
    activeTemplateId.value = templateId;
  }

  function selectPreviewSlide(slideId: number) {
    syncPreviewSelection(slideId);
  }

  function openPreviewCanvas(slideId?: number, source?: DeliverablePreviewSource) {
    if (!canPreviewDeck.value) {
      return;
    }

    if (!session.requireLogin('预览完整课件', '/')) {
      return;
    }

    deliverablePreviewSource.value = source ?? null;

    if (typeof slideId === 'number') {
      syncPreviewSelection(slideId);
    } else {
      syncPreviewSelection();
    }

    isPreviewCanvasOpen.value = true;
  }

  function closePreviewCanvas() {
    isPreviewCanvasOpen.value = false;
    deliverablePreviewSource.value = null;
  }

  async function downloadDeckFile(
    downloadUrl?: string,
    suggestedFileName?: string,
    format: 'pptx' | 'docx' | 'html' = 'pptx',
  ) {
    if (isExporting.value || loadingDeckId.value || (!downloadUrl && !slideDrafts.value.length)) {
      return;
    }

    if (!session.requireLogin('下载附件', '/')) {
      return;
    }

    const account = sessionVersion;
    const origin = composer.value;
    const deckId = selectedDeckId.value;
    const revision = latestRevisionLabel.value;
    const heading = lessonBrief.value.title.trim() || '未命名课件';
    backendError.value = '';
    isExporting.value = true;
    try {
      if (downloadUrl) {
        triggerStaticDownload(downloadUrl, suggestedFileName || heading + '.' + format);
      } else {
        const fileName = (sanitizeDownloadFilename(heading) || '课件草稿') + '-' + formatDownloadTimestamp() + '.pptx';
        const snapshot = {
          fileName,
          heading,
          lessonBrief: { ...lessonBrief.value },
          outline: outline.value.map((item) => ({ ...item })),
          slideDrafts: slideDrafts.value.map((slide) => ({ ...slide, bullets: [...slide.bullets] })),
          templateAccent: activeTemplate.value?.accent ?? '',
        };
        const { exportDeckPptx } = await import('@/utils/exportDeckPptx');
        if (account !== sessionVersion) {
          return;
        }
        await exportDeckPptx(snapshot);
      }

      const deckBeforeLogging = recentDecks.value.find((item) => item.id === deckId);
      if (deckId && account === sessionVersion && deckBeforeLogging) {
        try {
          const exportedDeck = await recordDeckExport(deckId, downloadUrl ? format : 'pptx', revision);
          if (account === sessionVersion && recentDecks.value.find((item) => item.id === deckId) === deckBeforeLogging) {
            upsertRecentDeck(exportedDeck, true);
          }
        } catch {
          if (account === sessionVersion && composer.value === origin) {
            backendError.value = '已开始下载，导出记录未能同步。';
          }
        }
      }
    } catch {
      if (account === sessionVersion && composer.value === origin) {
        backendError.value = '课件导出失败，请重试。';
      }
    } finally {
      isExporting.value = false;
    }
  }

  function downloadDeckDraft() {
    return downloadDeckFile();
  }

  async function selectDeck(deckId: string) {
    if (deletingDeckIds.has(deckId)) {
      return;
    }

    if (session.isAuthenticated) {
      const navigation = ++deckLoadVersion;
      loadingDeckId.value = deckId;
      backendError.value = '';
      try {
        const snapshot = await getDeck(deckId);
        if (navigation === deckLoadVersion) {
          activateDeck(snapshot);
        }
      } catch (error) {
        if (navigation === deckLoadVersion) {
          backendError.value = error instanceof Error ? error.message : '课件加载失败';
        }
      } finally {
        if (navigation === deckLoadVersion) {
          loadingDeckId.value = null;
        }
      }
      return;
    }

    const deck = recentDecks.value.find((item) => item.id === deckId);

    if (!deck) {
      return;
    }

    switchComposer(deckId);
    lessonBrief.value = {
      ...lessonBrief.value,
      title: deck.title,
      subject: deck.subject,
      notes: `${deck.focus}。延续当前的极简投屏风格，并保持每页只承载一个教学动作。`,
    };

    outline.value = initialOutline();
    slideDrafts.value = initialSlideDrafts();
    canPreviewDeck.value = true;
    releaseMessageAttachments(messages.value);
    clearComposerAttachments();
    clearComposerSelections();
    syncPreviewSelection(slideDrafts.value[0]?.id ?? null);
    messages.value = buildSeedMessages(lessonBrief.value, outline.value, slideDrafts.value);
    focusAnchor(outlineAnchorId);
  }

  async function deleteDecks(deckIds: string[]) {
    const ids = [...new Set(deckIds)].filter(Boolean);
    if (!ids.length) {
      return true;
    }

    if (ids.some((id) => deletingDeckIds.has(id) || deckComposers.get(id)?.pendingMessage ||
      (id === selectedDeckId.value && pendingMessage.value))) {
      backendError.value = '所选课件正在更新，请稍后再删除。';
      return false;
    }

    const account = sessionVersion;
    ids.forEach((id) => deletingDeckIds.add(id));
    backendError.value = '';
    try {
      if (session.isAuthenticated) {
        await batchDeleteDecks(ids);
      }
      if (account !== sessionVersion) {
        return false;
      }

      recentDecks.value = recentDecks.value.filter((deck) => !ids.includes(deck.id));
      if (selectedDeckId.value && ids.includes(selectedDeckId.value)) {
        const pendingSelection = loadingDeckId.value;
        prepareBlankWorkspace();
        if (pendingSelection && !ids.includes(pendingSelection)) {
          void selectDeck(pendingSelection);
        }
      } else if (loadingDeckId.value && ids.includes(loadingDeckId.value)) {
        invalidateDeckLoad();
      }
      for (const id of ids) {
        const draft = deckComposers.get(id);
        if (draft) {
          clearAttachments(draft);
          deckComposers.delete(id);
        }
      }
      return true;
    } catch (error) {
      if (account === sessionVersion) {
        backendError.value = error instanceof Error ? error.message : '历史课件删除失败';
      }
      return false;
    } finally {
      if (account === sessionVersion) {
        ids.forEach((id) => deletingDeckIds.delete(id));
      }
    }
  }

  function resetWorkspace() {
    backendError.value = '';
    prepareBlankWorkspace();
  }

  function updateOutlineForPrompt(prompt: string) {
    if (/互动|提问|练习/.test(prompt)) {
      outline.value = outline.value.map((item) =>
        item.id === 6
          ? {
              ...item,
              summary: '加入抢答、判断和错因追问，方便老师现场调动学生。',
              tone: '高参与',
            }
          : item.id === 1
            ? {
                ...item,
                summary: '开场先用情境图发问，再让学生快速猜测面积和哪些量有关。',
              }
            : item,
      );

      metrics.value = metrics.value.map((metric) =>
        metric.label === '互动节点'
          ? { ...metric, value: '5 个', detail: '新增抢答、投票与追问提醒' }
          : metric,
      );
    }

    if (/12 页|大纲|结构/.test(prompt)) {
      const hasRecapSlide = outline.value.some((item) => item.id === 8);

      if (!hasRecapSlide) {
        outline.value = [
          ...outline.value,
          {
            id: 8,
            title: '课堂回看',
            summary: '用一页总结学生易错点和教师板书收束。',
            duration: '2 分钟',
            tone: '复盘收尾',
          },
        ];
      }
    }
  }

  function updateSlideDraftsForPrompt(prompt: string) {
    if (/互动|提问|练习/.test(prompt)) {
      slideDrafts.value = slideDrafts.value.map((slide) =>
        slide.id === 6
          ? {
              ...slide,
              bullets: [
                '把练习拆成“观察 - 判断 - 追问”三段，便于老师现场带节奏。',
                '在第一题前加一个全班举手投票问题，快速判断学生理解程度。',
                '每题答案不直接露出，先留思考区和教师板书区。',
              ],
              narration: '先让学生表态，再追问“你为什么这样判断”，最后再给统一结论。',
              visual: '题目区与回答区做上下分层，右上角增加“互动提醒”标签。',
            }
          : slide.id === 1
            ? {
                ...slide,
                bullets: [
                  '封面问题改成“你觉得这个花坛的面积能怎么求？”',
                  '先让学生用旧知猜想，不立刻给公式。',
                  '封面下方预留一句学生回答摘录位。',
                ],
                narration: '开场不解释太多，先让学生说方法，再顺势转到今天的新图形。',
              }
            : slide,
      );
    }

    if (/12 页|大纲|结构/.test(prompt)) {
      const hasRecapSlide = slideDrafts.value.some((slide) => slide.id === 8);

      if (!hasRecapSlide) {
        slideDrafts.value = [
          ...slideDrafts.value,
          {
            id: 8,
            title: '课堂回看',
            objective: '用一页快速复盘常见错因，并收束整节课的板书重点。',
            bullets: [
              '列出 2 个学生最容易混淆的点，例如“斜边不能当高”。',
              '用一条板书总结今天真正学到的方法而不是只记公式。',
              '最后用一句话衔接课后巩固或下一课内容。',
            ],
            narration: '这页不讲新内容，只做复盘和收束，让课堂结尾更完整。',
            visual: '采用上下两区布局，上半区错因提示，下半区板书回看。',
          },
        ];
      }
    }

    if (/文字|可读性|投屏/.test(prompt)) {
      slideDrafts.value = slideDrafts.value.map((slide) => ({
        ...slide,
        bullets: slide.bullets.slice(0, 2),
        visual:
          slide.id === 4
            ? '减少说明文字，重点把“转化前后对应关系”做成高对比标注。'
            : '压缩文字量，确保每页最多 2 到 3 个信息点，方便后排观看。',
      }));
    }

    if (/第 4 页|探究/.test(prompt)) {
      slideDrafts.value = slideDrafts.value.map((slide) =>
        slide.id === 4
          ? {
              ...slide,
              bullets: [
                '第一步只展示原图，让学生先说“能不能变成熟悉图形”。',
                '第二步再播放剪拼动画，并同步标出底与高如何对应。',
                '第三步留一处停顿，邀请学生自己说出面积为什么不变。',
              ],
              narration: '老师在第二步动画结束后不要立刻说答案，先让学生用自己的话复述转化过程。',
              visual: '版式改成中间动画路径 + 两侧图形对照，中央只放一个核心结论。',
            }
          : slide,
      );
    }

    if (/模板|风格|配色|培训/.test(prompt)) {
      chooseTemplate('atlas');
      slideDrafts.value = slideDrafts.value.map((slide) => ({
        ...slide,
        visual: `已切换为「${activeTemplate.value.name}」方向，标题层级更强，信息块更适合展示型授课。`,
      }));

      metrics.value = metrics.value.map((metric) =>
        metric.label === '模板适配度'
          ? { ...metric, value: '95%', detail: '已切换为培训课信息布局' }
          : metric,
      );
    }
    syncPreviewSelection();
  }

  function applyComposerSelections(prompt: string, selections: ComposerSelection[]): SelectionUpdateResult {
    const changedOutlineIds = new Set<number>();
    const changedSlideIds = new Set<number>();
    const outlineSelections = new Map<number, ComposerSelection>();
    const slideSelections = new Map<number, ComposerSelection[]>();

    for (const selection of selections) {
      if (selection.kind === 'outline-summary' && selection.slideId) {
        outlineSelections.set(selection.slideId, selection);
        continue;
      }

      if (!selection.slideId) {
        continue;
      }

      const bucket = slideSelections.get(selection.slideId) ?? [];
      bucket.push(selection);
      slideSelections.set(selection.slideId, bucket);
    }

    if (outlineSelections.size) {
      outline.value = outline.value.map((item) => {
        const selection = outlineSelections.get(item.id);

        if (!selection) {
          return item;
        }

        changedOutlineIds.add(item.id);

        const selectionPrompt = buildSelectionPrompt(prompt, selection);

        return {
          ...item,
          summary: rewriteSelectedText(selection, selectionPrompt),
        };
      });
    }

    if (slideSelections.size) {
      slideDrafts.value = slideDrafts.value.map((slide) => {
        const currentSelections = slideSelections.get(slide.id);

        if (!currentSelections?.length) {
          return slide;
        }

        changedSlideIds.add(slide.id);

        const nextSlide: SlideDraftCard = {
          ...slide,
          bullets: [...slide.bullets],
        };

        for (const selection of currentSelections) {
          const selectionPrompt = buildSelectionPrompt(prompt, selection);

          switch (selection.kind) {
            case 'slide-objective':
              nextSlide.objective = rewriteSelectedText(selection, selectionPrompt);
              break;
            case 'slide-bullet':
              if (typeof selection.itemIndex === 'number' && nextSlide.bullets[selection.itemIndex]) {
                nextSlide.bullets[selection.itemIndex] = rewriteSelectedText(selection, selectionPrompt);
              }
              break;
            case 'slide-narration':
              nextSlide.narration = rewriteSelectedText(selection, selectionPrompt);
              break;
            case 'slide-visual':
              nextSlide.visual = rewriteSelectedText(selection, selectionPrompt);
              break;
            default:
              break;
          }
        }

        return nextSlide;
      });
    }

    syncPreviewSelection();

    return {
      changedOutlineIds: [...changedOutlineIds],
      changedSlideIds: [...changedSlideIds],
      targetLabel: selections.length === 1 ? selections[0].label : `${selections.length} 个圈选元素`,
      changes: selections.map((selection) => `${selection.label}：${summarizeSelectionIntent(buildSelectionPrompt(prompt, selection), selection)}`),
    };
  }

  function buildComposerSelectionReply(selections: ComposerSelection[]) {
    if (selections.length === 1) {
      return `我已经按你圈选的「${selections[0].label}」做了局部改写，并把更新结果重新挂回聊天流里。`;
    }

    return `我已经按你圈选的 ${selections.length} 个元素做了局部改写，下面只展示这次真正受影响的片段。`;
  }

  function buildArtifactsForComposerSelections(result: SelectionUpdateResult) {
    const artifacts: ChatArtifact[] = [];

    if (result.changedSlideIds.length) {
      artifacts.push(
        createSlidesArtifact(
          slideDrafts.value.filter((slide) => result.changedSlideIds.includes(slide.id)),
          '已更新的局部页面',
          '只展示这次圈选后真正发生变化的页面内容。',
        ),
      );
    }

    if (result.changedOutlineIds.length) {
      artifacts.push(
        createOutlineArtifact(
          outline.value.filter((item) => result.changedOutlineIds.includes(item.id)),
          '已更新的大纲片段',
          '这些大纲条目已经按你的圈选做了定向改写。',
        ),
      );
    }

    artifacts.push(
      createRevisionArtifact(
        result.targetLabel,
        result.changes,
        '已把圈选元素和改写结果同步进聊天流，你可以继续追加更多元素再改。',
        '圈选修改结果',
      ),
    );

    artifacts.push(
      createDeliverableArtifact(
        result.targetLabel,
        '已根据本轮局部修改生成最新的课件演示文件，可直接预览或下载。',
      ),
    );

    return artifacts;
  }

  function buildAssistantReply(prompt: string) {
    if (/互动|提问|练习/.test(prompt)) {
      return '我已经把互动增强后的页面直接塞回这条对话里了。你会在下面看到受影响的页面内容和这次局部修改结果。';
    }

    if (/模板|风格|配色|培训/.test(prompt)) {
      return `我把模板方向切到「${activeTemplate.value.name}」，并把受影响页面的视觉说明一起嵌入聊天里，方便你边看边继续改。`;
    }

    if (/12 页|大纲|结构/.test(prompt)) {
      return '我已经把更新后的完整结构直接回灌到聊天流里，并补了一页课堂回看，右侧导航也会同步增加定位入口。';
    }

    if (/文字|可读性|投屏/.test(prompt)) {
      return '我已按投屏阅读重新压缩文字量，下面会直接展示被改动的页面内容和本轮修改摘要。';
    }

    if (/第 4 页|探究/.test(prompt)) {
      return '第 4 页探究过程我已经单独重写，并把改后的页面内容和修改点直接挂在下面。';
    }

    return '我会先识别授课目标、学生基础和课堂节奏，再把大纲和关键页面直接嵌入这条对话里给你继续改。';
  }

  function buildArtifactsForPrompt(prompt: string) {
    if (/互动|提问|练习/.test(prompt)) {
      return [
        createSlidesArtifact(
          slideDrafts.value.filter((slide) => [1, 6].includes(slide.id)),
          '受影响页面',
          '互动增强后的关键页面已经直接回写到聊天里。',
        ),
        createRevisionArtifact('课堂练习与互动设计', [
          '导入页增加猜想提问与学生回答摘录位',
          '练习页改成“观察 - 判断 - 追问”三段式互动',
          '答案露出延后，保留教师追问节奏',
        ]),
        createDeliverableArtifact('课堂练习与互动设计'),
      ];
    }

    if (/模板|风格|配色|培训/.test(prompt)) {
      return [
        createRevisionArtifact('模板方向切换', [
          `已切换到「${activeTemplate.value.name}」模板`,
          '信息分层更强，适合展示型授课',
          '关键页视觉说明已同步更新',
        ]),
        createSlidesArtifact(
          slideDrafts.value.filter((slide) => [1, 4].includes(slide.id)),
          '视觉受影响页面',
          '这些页面的视觉表达已经按新的模板方向改写。',
        ),
        createDeliverableArtifact('模板方向切换'),
      ];
    }

    if (/12 页|大纲|结构/.test(prompt)) {
      return [
        createOutlineArtifact(outline.value, '更新后的完整大纲', '最新结构已经进入聊天流，你可以直接指定某一页继续改。'),
        createSlidesArtifact(
          slideDrafts.value.filter((slide) => [1, 4, 8].includes(slide.id)),
          '新加入的关键页面',
          '先把最值得马上排版的页面放到聊天里给你确认。',
        ),
        createDeliverableArtifact('完整大纲与逐页草稿'),
      ];
    }

    if (/文字|可读性|投屏/.test(prompt)) {
      return [
        createSlidesArtifact(
          slideDrafts.value.filter((slide) => [4, 6].includes(slide.id)),
          '压缩后的页面内容',
          '以下页面已控制信息密度，更适合教室投屏。',
        ),
        createRevisionArtifact('投屏可读性优化', [
          '每页压缩为 2 到 3 个信息点',
          '重点公式和结论改成高对比表达',
          '减少解释性长句，保留讲述空间',
        ]),
        createDeliverableArtifact('投屏可读性优化'),
      ];
    }

    if (/第 4 页|探究/.test(prompt)) {
      return [
        createSlidesArtifact(
          slideDrafts.value.filter((slide) => slide.id === 4),
          '第 4 页重写结果',
          '这里只展示被点名重写的页面，方便你局部确认。',
        ),
        createRevisionArtifact('第 4 页探究过程', [
          '动画路径改得更聚焦，避免信息分散',
          '补上学生先说、老师后收束的节奏提醒',
          '保留板书停顿，方便课堂现场推进',
        ]),
        createDeliverableArtifact('第 4 页探究过程'),
      ];
    }

    return [
      createOutlineArtifact(outline.value),
      createSlidesArtifact(slideDrafts.value),
      createDeliverableArtifact('当前课件结果'),
    ];
  }

  async function sendPrompt(rawPrompt: string, options?: { displayText?: string; requirements?: RequirementPair[] }) {
    const prompt = rawPrompt.trim();
    const displayText = options?.displayText?.trim() || prompt;

    if (!prompt || isThinking.value || isBootstrapping.value || loadingDeckId.value) {
      return;
    }

    if (!session.allowGuestConversation()) {
      return;
    }

    const selectedContext = composerSelections.value.map((item) => ({ ...item }));
    const attachedFiles = composerAttachments.value.map((item) => ({ ...item }));

    if (session.isAuthenticated) {
      const account = sessionVersion;
      const target = composer.value;
      let deckId = selectedDeckId.value;
      if (deckId && deletingDeckIds.has(deckId)) {
        target.sendError = '课件正在删除，请稍后重试。';
        return;
      }
      const draftAtSend = target.draft;
      const selectionsAtSend = target.selections;
      const attachmentsAtSend = target.attachments;
      const files = attachedFiles.map((attachment) => target.files.get(attachment.id));
      target.pendingMessage = {
        id: -Date.now(),
        role: 'user',
        text: displayText,
        meta: '发送中',
        attachments: attachedFiles.length ? attachedFiles : undefined,
      };
      target.sendError = '';
      backendError.value = '';

      try {
        if (!deckId) {
          const snapshot = await createDeck({ templateId: activeTemplateId.value });
          if (account !== sessionVersion) {
            return;
          }
          deckId = snapshot.recentDeckItem.id;
          deckComposers.set(deckId, target);
          if (composer.value === target) {
            selectedDeckId.value = deckId;
            hydrateSnapshot(snapshot, { moveRecentToTop: true });
          } else {
            upsertRecentDeck(snapshot.recentDeckItem, true);
          }
        }

        const uploads = await Promise.all(files.map((file) => file ? uploadFile(file) : null));
        if (account !== sessionVersion) {
          return;
        }
        const response = await sendDeckMessage(deckId, {
          prompt,
          displayText,
          selectedBlocks: selectedContext,
          requirements: options?.requirements ?? [],
          attachmentIds: uploads.flatMap((file) => file ? [file.id] : []),
        });
        if (account !== sessionVersion) {
          return;
        }

        if (target.draft === draftAtSend) {
          target.draft = '';
        }
        if (target.attachments === attachmentsAtSend) {
          clearAttachments(target);
        }
        if (target.selections === selectionsAtSend) {
          target.selections = [];
          if (composer.value === target) {
            focusComposerSelectionId.value = null;
          }
        }
        if (loadingDeckId.value === deckId) {
          invalidateDeckLoad();
          activateDeck(response.snapshot, { moveRecentToTop: true });
        } else if (composer.value === target && selectedDeckId.value === deckId) {
          hydrateSnapshot(response.snapshot, { moveRecentToTop: true });
        } else {
          upsertRecentDeck(response.recentDeckItem, true);
        }
        if (composer.value === target) {
          focusAnchor(response.assistantMessage.artifacts?.[0]?.anchorId ?? outlineAnchorId);
        }
      } catch (error) {
        if (account === sessionVersion) {
          target.sendError = error instanceof Error ? error.message : '消息发送失败';
        }
      } finally {
        target.pendingMessage = null;
        if (account !== sessionVersion || (composer.value !== target && !deckId)) {
          clearAttachments(target);
        }
      }
      return;
    }

    messages.value.push({
      id: Date.now(),
      role: 'user',
      text: displayText,
      meta: '刚刚',
      attachments: attachedFiles.length ? attachedFiles : undefined,
    });

    composerDraft.value = '';
    clearComposerAttachments(false);
    clearComposerSelections();
    guestThinking.value = true;
    const origin = composer.value;
    let reply = '';
    let artifacts: ChatArtifact[] = [];

    if (selectedContext.length) {
      const selectionResult = applyComposerSelections(prompt, selectedContext);

      reply = buildComposerSelectionReply(selectedContext);
      artifacts = buildArtifactsForComposerSelections(selectionResult);
    } else {
      updateOutlineForPrompt(prompt);
      updateSlideDraftsForPrompt(prompt);

      reply = buildAssistantReply(prompt);
      artifacts = buildArtifactsForPrompt(prompt);
    }

    window.setTimeout(() => {
      if (composer.value !== origin) {
        return;
      }
      canPreviewDeck.value = artifacts.some((artifact) => artifact.kind === 'slides') || canPreviewDeck.value;

      messages.value.push({
        id: Date.now() + 1,
        role: 'assistant',
        text: reply,
        meta: '已同步到聊天结果',
        artifacts,
      });

      guestThinking.value = false;
      focusAnchor(artifacts[0]?.anchorId ?? outlineAnchorId);
    }, 780);
  }

  return {
    activeTemplate,
    activeTemplateId,
    addComposerAttachments,
    backendError,
    chatSections,
    clearComposerAttachments,
    clearComposerSelections,
    composerAttachments,
    composerDraft,
    composerSelections,
    confirmComposerSelectionInstruction,
    confirmFilledComposerSelections,
    conversationCount,
    canPreviewDeck,
    canExportDraft,
    createOutlineSelection,
    createSlideSelection,
    focusAnchor,
    focusAnchorId,
    focusComposerSelection,
    focusComposerSelectionId,
    focusComposerSelectionRequestKey,
    focusRequestKey,
    hasDeckStructure,
    hasStartedConversation,
    initializeWorkspace,
    isInspectorCollapsed,
    isBootstrapping,
    isExporting,
    loadingDeckId,
    isPreviewCanvasOpen,
    deliverablePreviewSource,
    isSidebarCollapsed,
    isThinking,
    lessonBrief,
    messages,
    pendingMessage,
    sendError,
    metrics,
    outline,
    previewSlide,
    quickPrompts,
    recentDecks,
    refreshRecentDecks,
    refreshTemplates,
    selectedDeckId,
    selectedPreviewSlideId,
    slideDrafts,
    slideNavigation,
    templates,
    chooseTemplate,
    closePreviewCanvas,
    downloadDeckDraft,
    downloadDeckFile,
    openPreviewCanvas,
    removeComposerAttachment,
    removeComposerSelection,
    resetWorkspace,
    selectPreviewSlide,
    selectDeck,
    deleteDecks,
    sendPrompt,
    toggleInspectorCollapsed,
    toggleSidebarCollapsed,
    toggleComposerSelection,
    updateComposerSelectionInstruction,
  };
});
