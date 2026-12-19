import { describe, expect, it } from 'vitest';
import { existsSync, mkdirSync, statSync } from 'node:fs';
import { tmpdir } from 'node:os';
import path from 'node:path';
import {
  DeckOverflowError,
  SLIDE_HEIGHT_IN,
  SLIDE_LAYOUT,
  SLIDE_WIDTH_IN,
  boxToPercentStyle,
  detectDeckOverflow,
  progressFillWidth,
} from '@/utils/deckLayout';
import { exportDeckPptx } from '@/utils/exportDeckPptx';
import type { LessonBrief, SlideDraftCard, SlideOutlineItem } from '@/types/studio';

const brief: Pick<LessonBrief, 'duration' | 'scenario'> = { duration: '40 分钟', scenario: '新授课' };

function slide(id: number, patch: Partial<SlideDraftCard> = {}): SlideDraftCard {
  return {
    id,
    title: `第 ${id} 页标题`,
    objective: '理解平行四边形的面积公式并能简单应用',
    bullets: ['把平行四边形剪拼成长方形', '发现底和高与长方形长宽的关系'],
    narration: '先让学生动手剪拼，再引导观察对应关系。',
    visual: '剪拼前后对照图',
    ...patch,
  };
}

function outlineOf(slides: SlideDraftCard[]): SlideOutlineItem[] {
  return slides.map((item) => ({
    id: item.id,
    title: item.title,
    summary: '概要',
    duration: '10 分钟',
    tone: '探究',
  }));
}

describe('共享布局计算', () => {
  it('英寸坐标与百分比换算保持一致', () => {
    const style = boxToPercentStyle(SLIDE_LAYOUT.title);
    expect(Number.parseFloat(style.left)).toBeCloseTo((0.65 / SLIDE_WIDTH_IN) * 100, 2);
    expect(Number.parseFloat(style.top)).toBeCloseTo((0.88 / SLIDE_HEIGHT_IN) * 100, 2);
    expect(Number.parseFloat(style.width)).toBeCloseTo((8.0 / SLIDE_WIDTH_IN) * 100, 2);
    expect(Number.parseFloat(style.height)).toBeCloseTo((0.78 / SLIDE_HEIGHT_IN) * 100, 2);
  });

  it('进度条按当前页占比计算填充宽度', () => {
    const total = SLIDE_LAYOUT.progressTrack.w;
    expect(progressFillWidth(0, 4)).toBeCloseTo(total * 0.25, 3);
    expect(progressFillWidth(3, 4)).toBeCloseTo(total, 3);
    expect(progressFillWidth(2, 0)).toBe(0);
    expect(SLIDE_HEIGHT_IN).toBeGreaterThan(0);
  });
});

describe('导出前溢出检测', () => {
  it('正常内容不产生溢出问题', () => {
    const slides = [slide(1), slide(2)];
    expect(detectDeckOverflow({ lessonBrief: brief, outline: outlineOf(slides), slideDrafts: slides })).toEqual([]);
  });

  it('要点文本过长时能定位到具体页与字段', () => {
    const longBullets = Array.from({ length: 12 }, () => '这是一条非常长的课堂要点，用来验证排版溢出检查能否发现问题');
    const slides = [slide(1), slide(2, { bullets: longBullets })];
    const issues = detectDeckOverflow({ lessonBrief: brief, outline: outlineOf(slides), slideDrafts: slides });

    expect(issues.length).toBe(1);
    expect(issues[0].slideId).toBe(2);
    expect(issues[0].field).toBe('bullets');
    expect(issues[0].label).toBe('页面要点');
    expect(issues[0].message).toContain('第 02 页「页面要点」');
  });

  it('标题超长同样会被检出', () => {
    const slides = [slide(1, { title: '这是一个明显超过单行标题容量的特别特别长的页面标题' })];
    const issues = detectDeckOverflow({ lessonBrief: brief, outline: outlineOf(slides), slideDrafts: slides });
    expect(issues.some((item) => item.slideId === 1 && item.field === 'title')).toBe(true);
  });

  it('正常内容可以成功导出 PPTX 文件', async () => {
    const outDir = path.join(tmpdir(), 'edu-copilot-export-test');
    mkdirSync(outDir, { recursive: true });
    const fileName = path.join(outDir, 'ok.pptx');
    const slides = [slide(1), slide(2)];
    await exportDeckPptx({
      fileName,
      heading: '测试课件',
      lessonBrief: { subject: '小学数学', ...brief },
      outline: outlineOf(slides),
      slideDrafts: slides,
      templateAccent: '#2F6F5E',
    });
    expect(existsSync(fileName)).toBe(true);
    expect(statSync(fileName).size).toBeGreaterThan(10_000);
  });

  it('导出函数遇到溢出时抛出带定位信息的错误', async () => {
    const longBullets = Array.from({ length: 12 }, () => '这是一条非常长的课堂要点，用来验证排版溢出检查能否发现问题');
    const slides = [slide(1), slide(2, { bullets: longBullets })];
    await expect(
      exportDeckPptx({
        fileName: 'test.pptx',
        heading: '测试课件',
        lessonBrief: { subject: '小学数学', ...brief },
        outline: outlineOf(slides),
        slideDrafts: slides,
        templateAccent: '#2F6F5E',
      }),
    ).rejects.toBeInstanceOf(DeckOverflowError);
    await expect(
      exportDeckPptx({
        fileName: 'test.pptx',
        heading: '测试课件',
        lessonBrief: { subject: '小学数学', ...brief },
        outline: outlineOf(slides),
        slideDrafts: slides,
        templateAccent: '#2F6F5E',
      }),
    ).rejects.toMatchObject({ firstIssue: { slideId: 2, field: 'bullets' } });
  });
});