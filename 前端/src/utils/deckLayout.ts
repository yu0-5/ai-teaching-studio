import type { LessonBrief, SlideDraftCard, SlideOutlineItem } from '@/types/studio';

/**
 * 课件页面的唯一布局定义。
 * 单位是英寸（13.333 x 7.5，对应 16:9 宽屏）。
 * Vue 预览画布通过 boxToPercentStyle() 换算成百分比定位，
 * PptxGenJS 导出直接使用英寸坐标，二者共用同一份坐标与字号，保证所见即所得。
 */
export const SLIDE_WIDTH_IN = 13.333;
export const SLIDE_HEIGHT_IN = 7.5;

export interface LayoutBox {
  x: number;
  y: number;
  w: number;
  h: number;
}

export const SLIDE_LAYOUT = {
  subjectBadge: { x: 0.65, y: 0.42, w: 3.9, h: 0.28 },
  pageBadge: { x: 11.45, y: 0.42, w: 1.25, h: 0.28 },
  title: { x: 0.65, y: 0.88, w: 8.0, h: 0.78 },
  objective: { x: 0.85, y: 1.82, w: 7.6, h: 0.74 },
  bulletsPanel: { x: 0.65, y: 2.78, w: 8.0, h: 3.82 },
  bulletsText: { x: 0.92, y: 3.32, w: 7.46, h: 3.05 },
  rhythmPanel: { x: 8.9, y: 0.88, w: 3.78, h: 1.22 },
  narrationPanel: { x: 8.9, y: 2.22, w: 3.78, h: 1.5 },
  visualPanel: { x: 8.9, y: 3.84, w: 3.78, h: 1.5 },
  progressPanel: { x: 8.9, y: 5.46, w: 3.78, h: 1.14 },
  progressTrack: { x: 9.15, y: 5.98, w: 3.28, h: 0.18 },
} as const satisfies Record<string, LayoutBox>;

export const SLIDE_FONTS = {
  title: 26,
  objective: 13,
  bullets: 15,
  narration: 11,
  visual: 11,
  duration: 18,
  tone: 10,
  badge: 11,
} as const;

/** 把英寸坐标换算为预览画布上的绝对定位百分比样式 */
export function boxToPercentStyle(box: LayoutBox): Record<string, string> {
  return {
    left: `${(box.x / SLIDE_WIDTH_IN) * 100}%`,
    top: `${(box.y / SLIDE_HEIGHT_IN) * 100}%`,
    width: `${(box.w / SLIDE_WIDTH_IN) * 100}%`,
    height: `${(box.h / SLIDE_HEIGHT_IN) * 100}%`,
  };
}

/** 子元素相对父容器（例如面板内部文本区）的百分比定位样式 */
export function boxToRelativeStyle(box: LayoutBox, parent: LayoutBox): Record<string, string> {
  return {
    left: `${((box.x - parent.x) / parent.w) * 100}%`,
    top: `${((box.y - parent.y) / parent.h) * 100}%`,
    width: `${(box.w / parent.w) * 100}%`,
    height: `${(box.h / parent.h) * 100}%`,
  };
}

/** 把导出用的磅值换算为预览画布的容器查询宽度单位（1cqw = 页面宽度的 1%） */
export function fontPtToCqw(pt: number): string {
  return `${((pt / 72 / SLIDE_WIDTH_IN) * 100).toFixed(3)}cqw`;
}

/** 每页课堂进度条：按当前页序号占整套课件的比例计算填充宽度（英寸） */
export function progressFillWidth(slideIndex: number, slideCount: number): number {
  if (slideCount <= 0) {
    return 0;
  }
  const ratio = Math.min(1, Math.max(0, (slideIndex + 1) / slideCount));
  return Math.round(SLIDE_LAYOUT.progressTrack.w * ratio * 1000) / 1000;
}

export type OverflowField = 'title' | 'objective' | 'bullets' | 'narration' | 'visual' | 'duration' | 'tone';

export interface OverflowIssue {
  slideId: number;
  field: OverflowField;
  label: string;
  /** 估算占用宽度单位，中日韩全角字符记 1，半角字符约记 0.55 */
  actualUnits: number;
  capacityUnits: number;
  message: string;
}

const FIELD_LABELS: Record<OverflowField, string> = {
  title: '页面标题',
  objective: '学习目标',
  bullets: '页面要点',
  narration: '讲述提示',
  visual: '视觉提示',
  duration: '课堂节奏',
  tone: '节奏说明',
};

const CJK_PATTERN = /[\u2E80-\u9FFF\uF900-\uFAFF\uFF00-\uFFEF]/;

/** 估算一段文本的排版宽度单位：全角字符按 1em，半角字符按约 0.55em，空格按 0.33em */
export function textUnits(text: string): number {
  let units = 0;
  for (const char of text ?? '') {
    if (char === '\n') {
      continue;
    }
    if (CJK_PATTERN.test(char)) {
      units += 1;
    } else if (/\s/.test(char)) {
      units += 0.33;
    } else {
      units += 0.55;
    }
  }
  return Math.round(units * 100) / 100;
}

/**
 * 估算文本框容量（单位同上）。
 * 行高按 fontPt * lineHeight 计算，单行宽度按 box.w * 72 / fontPt 计算（1 个全角字约 1em）。
 */
export function estimateTextCapacity(box: LayoutBox, fontPt: number, lineHeight = 1.25): number {
  const widthPt = box.w * 72;
  const heightPt = box.h * 72;
  const lineHeightPt = fontPt * lineHeight;
  const lines = Math.max(1, Math.floor(heightPt / lineHeightPt));
  const unitsPerLine = Math.max(1, Math.floor(widthPt / fontPt));
  const safeFactor = 0.94; // 留出标点避头尾、字距等排版损耗
  return Math.round(lines * unitsPerLine * safeFactor * 100) / 100;
}

function issueOf(slideId: number, field: OverflowField, text: string, capacity: number): OverflowIssue | null {
  const actual = textUnits(text);
  if (actual <= capacity) {
    return null;
  }
  const label = FIELD_LABELS[field];
  return {
    slideId,
    field,
    label,
    actualUnits: actual,
    capacityUnits: capacity,
    message: `第 ${String(slideId).padStart(2, '0')} 页「${label}」超出可排版范围（约 ${Math.ceil(actual)} / ${Math.floor(capacity)} 字），请删减后再导出`,
  };
}

export interface DeckOverflowInput {
  lessonBrief: Pick<LessonBrief, 'duration' | 'scenario'>;
  outline: SlideOutlineItem[];
  slideDrafts: SlideDraftCard[];
}

/**
 * 导出前检查：按共享布局与字号估算每页文本是否溢出，
 * 返回的每条问题都带 slideId 与 field，供前端定位到具体页和字段。
 */
export function detectDeckOverflow(input: DeckOverflowInput): OverflowIssue[] {
  const outlineById = new Map(input.outline.map((item) => [item.id, item]));
  const innerNarrationBox: LayoutBox = {
    ...SLIDE_LAYOUT.narrationPanel,
    x: SLIDE_LAYOUT.narrationPanel.x + 0.24,
    y: SLIDE_LAYOUT.narrationPanel.y + 0.44,
    w: SLIDE_LAYOUT.narrationPanel.w - 0.48,
    h: SLIDE_LAYOUT.narrationPanel.h - 0.62,
  };
  const innerVisualBox: LayoutBox = {
    ...SLIDE_LAYOUT.visualPanel,
    x: SLIDE_LAYOUT.visualPanel.x + 0.24,
    y: SLIDE_LAYOUT.visualPanel.y + 0.44,
    w: SLIDE_LAYOUT.visualPanel.w - 0.48,
    h: SLIDE_LAYOUT.visualPanel.h - 0.62,
  };

  const titleCapacity = estimateTextCapacity(SLIDE_LAYOUT.title, SLIDE_FONTS.title, 1.1);
  const objectiveCapacity = estimateTextCapacity(SLIDE_LAYOUT.objective, SLIDE_FONTS.objective, 1.3);
  const bulletsCapacity = estimateTextCapacity(SLIDE_LAYOUT.bulletsText, SLIDE_FONTS.bullets, 1.5);
  const narrationCapacity = estimateTextCapacity(innerNarrationBox, SLIDE_FONTS.narration, 1.5);
  const visualCapacity = estimateTextCapacity(innerVisualBox, SLIDE_FONTS.visual, 1.5);
  const durationCapacity = estimateTextCapacity(
    { ...SLIDE_LAYOUT.rhythmPanel, w: SLIDE_LAYOUT.rhythmPanel.w - 0.48, h: 0.36 },
    SLIDE_FONTS.duration,
    1.2,
  );
  const toneCapacity = estimateTextCapacity(
    { ...SLIDE_LAYOUT.rhythmPanel, w: SLIDE_LAYOUT.rhythmPanel.w - 0.48, h: 0.3 },
    SLIDE_FONTS.tone,
    1.3,
  );

  const issues: OverflowIssue[] = [];
  for (const slide of input.slideDrafts) {
    const outlineItem = outlineById.get(slide.id);
    const bulletsText = (slide.bullets ?? []).join('\n');
    const candidates: Array<OverflowIssue | null> = [
      issueOf(slide.id, 'title', slide.title ?? '', titleCapacity),
      issueOf(slide.id, 'objective', slide.objective ?? '', objectiveCapacity),
      issueOf(slide.id, 'bullets', bulletsText, bulletsCapacity),
      issueOf(slide.id, 'narration', slide.narration ?? '', narrationCapacity),
      issueOf(slide.id, 'visual', slide.visual ?? '', visualCapacity),
      issueOf(slide.id, 'duration', outlineItem?.duration ?? input.lessonBrief.duration ?? '', durationCapacity),
      issueOf(slide.id, 'tone', outlineItem?.tone ?? input.lessonBrief.scenario ?? '', toneCapacity),
    ];
    for (const issue of candidates) {
      if (issue) {
        issues.push(issue);
      }
    }
  }
  return issues;
}

/** 导出时若存在溢出，抛出该错误，调用方据 firstIssue 定位到具体页与字段 */
export class DeckOverflowError extends Error {
  readonly issues: OverflowIssue[];

  constructor(issues: OverflowIssue[]) {
    super(issues[0]?.message ?? '课件内容超出可排版范围');
    this.name = 'DeckOverflowError';
    this.issues = issues;
  }

  get firstIssue(): OverflowIssue | undefined {
    return this.issues[0];
  }
}