import PptxGenJS from 'pptxgenjs';
import type { LessonBrief, SlideDraftCard, SlideOutlineItem } from '@/types/studio';
import {
  DeckOverflowError,
  SLIDE_FONTS,
  SLIDE_LAYOUT,
  SLIDE_WIDTH_IN,
  detectDeckOverflow,
  progressFillWidth,
} from '@/utils/deckLayout';

function normalizeHexColor(value: string, fallback = '151515') {
  const match = value.trim().match(/^#?([0-9a-fA-F]{6})$/);
  return match ? match[1].toUpperCase() : fallback;
}

export async function exportDeckPptx({ fileName, heading, lessonBrief, outline, slideDrafts, templateAccent }: {
  fileName: string;
  heading: string;
  lessonBrief: Pick<LessonBrief, 'subject' | 'duration' | 'scenario'>;
  outline: SlideOutlineItem[];
  slideDrafts: SlideDraftCard[];
  templateAccent: string;
}) {
  // 导出前先按共享布局做溢出检查，有问题时抛出带 slideId/field 的错误，由调用方定位
  const overflowIssues = detectDeckOverflow({ lessonBrief, outline, slideDrafts });
  if (overflowIssues.length > 0) {
    throw new DeckOverflowError(overflowIssues);
  }

  const pptx = new PptxGenJS();
  const accent = normalizeHexColor(templateAccent);
  const textMain = '1D1D1D';
  const textSubtle = '6B6B6B';
  const borderColor = 'E6E0D7';
  const panelBg = 'FFFDFC';
  const panelWhite = 'FFFFFF';
  const trackColor = 'E6E0D7';
  const slideCount = slideDrafts.length;
  const box = SLIDE_LAYOUT;

  pptx.layout = 'LAYOUT_WIDE';
  pptx.author = '智能课件工作台';
  pptx.company = '智能课件工作台';
  pptx.subject = lessonBrief.subject;
  pptx.title = heading;

  slideDrafts.forEach((slideDraft, index) => {
    const slide = pptx.addSlide();
    const slideOutline = outline.find((item) => item.id === slideDraft.id);
    const pageNo = String(slideDraft.id).padStart(2, '0');

    slide.background = { color: 'F7F4EE' };
    slide.addShape(pptx.ShapeType.rect, {
      x: 0,
      y: 0,
      w: SLIDE_WIDTH_IN,
      h: 0.24,
      line: { color: accent, transparency: 100 },
      fill: { color: accent },
    });

    // 顶部学科徽标与页码（与预览共用同一坐标）
    slide.addText(lessonBrief.subject || '教学课件', {
      ...box.subjectBadge,
      fontSize: SLIDE_FONTS.badge,
      color: textSubtle,
      bold: true,
      valign: 'middle',
      margin: 0,
      fit: 'shrink',
    });
    slide.addText(`第 ${pageNo} 页 / 共 ${String(slideCount).padStart(2, '0')} 页`, {
      ...box.pageBadge,
      fontSize: SLIDE_FONTS.badge,
      color: textSubtle,
      align: 'right',
      valign: 'middle',
      margin: 0,
      fit: 'shrink',
    });

    slide.addText(slideDraft.title, {
      ...box.title,
      fontSize: SLIDE_FONTS.title,
      bold: true,
      color: textMain,
      valign: 'middle',
      margin: 0,
      fit: 'shrink',
    });

    slide.addText(slideDraft.objective, {
      ...box.objective,
      fontSize: SLIDE_FONTS.objective,
      color: textSubtle,
      valign: 'middle',
      margin: 0,
      fit: 'shrink',
    });

    // 页面要点面板
    slide.addShape(pptx.ShapeType.roundRect, {
      ...box.bulletsPanel,
      line: { color: borderColor, width: 1 },
      fill: { color: panelBg },
    });
    slide.addText('页面要点', {
      x: box.bulletsPanel.x + 0.27,
      y: box.bulletsPanel.y + 0.22,
      w: 1.5,
      h: 0.22,
      fontSize: 10,
      color: textSubtle,
      bold: true,
      margin: 0,
    });
    slide.addText(slideDraft.bullets.map((bullet) => '• ' + bullet).join('\n'), {
      ...box.bulletsText,
      fontSize: SLIDE_FONTS.bullets,
      color: textMain,
      valign: 'top',
      margin: 0,
      fit: 'shrink',
      lineSpacingMultiple: 1.25,
    });

    // 课堂节奏面板
    slide.addShape(pptx.ShapeType.roundRect, {
      ...box.rhythmPanel,
      line: { color: borderColor, width: 1 },
      fill: { color: panelWhite },
    });
    slide.addText('课堂节奏', {
      x: box.rhythmPanel.x + 0.24,
      y: box.rhythmPanel.y + 0.2,
      w: 1.5,
      h: 0.2,
      fontSize: 10,
      color: textSubtle,
      bold: true,
      margin: 0,
    });
    slide.addText(slideOutline?.duration ?? lessonBrief.duration, {
      x: box.rhythmPanel.x + 0.24,
      y: box.rhythmPanel.y + 0.46,
      w: box.rhythmPanel.w - 0.48,
      h: 0.36,
      fontSize: SLIDE_FONTS.duration,
      color: textMain,
      bold: true,
      valign: 'middle',
      margin: 0,
      fit: 'shrink',
    });
    slide.addText(slideOutline?.tone ?? lessonBrief.scenario, {
      x: box.rhythmPanel.x + 0.24,
      y: box.rhythmPanel.y + 0.86,
      w: box.rhythmPanel.w - 0.48,
      h: 0.28,
      fontSize: SLIDE_FONTS.tone,
      color: textSubtle,
      valign: 'middle',
      margin: 0,
      fit: 'shrink',
    });

    // 讲述提示（同时写入演讲者备注）
    slide.addShape(pptx.ShapeType.roundRect, {
      ...box.narrationPanel,
      line: { color: borderColor, width: 1 },
      fill: { color: panelWhite },
    });
    slide.addText('讲述提示', {
      x: box.narrationPanel.x + 0.24,
      y: box.narrationPanel.y + 0.2,
      w: 1.6,
      h: 0.2,
      fontSize: 10,
      color: textSubtle,
      bold: true,
      margin: 0,
    });
    slide.addText(slideDraft.narration, {
      x: box.narrationPanel.x + 0.24,
      y: box.narrationPanel.y + 0.46,
      w: box.narrationPanel.w - 0.48,
      h: box.narrationPanel.h - 0.64,
      fontSize: SLIDE_FONTS.narration,
      color: textMain,
      valign: 'top',
      margin: 0,
      fit: 'shrink',
      lineSpacingMultiple: 1.2,
    });

    // 视觉提示
    slide.addShape(pptx.ShapeType.roundRect, {
      ...box.visualPanel,
      line: { color: accent, width: 1 },
      fill: { color: 'FEFCF7' },
    });
    slide.addText('视觉提示', {
      x: box.visualPanel.x + 0.24,
      y: box.visualPanel.y + 0.2,
      w: 1.6,
      h: 0.2,
      fontSize: 10,
      color: textSubtle,
      bold: true,
      margin: 0,
    });
    slide.addText(slideDraft.visual, {
      x: box.visualPanel.x + 0.24,
      y: box.visualPanel.y + 0.46,
      w: box.visualPanel.w - 0.48,
      h: box.visualPanel.h - 0.64,
      fontSize: SLIDE_FONTS.visual,
      color: textMain,
      valign: 'top',
      margin: 0,
      fit: 'shrink',
      lineSpacingMultiple: 1.2,
    });

    // 课堂进度条：轨道与填充均为原生可编辑形状
    slide.addShape(pptx.ShapeType.roundRect, {
      ...box.progressPanel,
      line: { color: borderColor, width: 1 },
      fill: { color: panelWhite },
    });
    slide.addText('课堂进度', {
      x: box.progressPanel.x + 0.24,
      y: box.progressPanel.y + 0.2,
      w: 1.6,
      h: 0.2,
      fontSize: 10,
      color: textSubtle,
      bold: true,
      margin: 0,
    });
    slide.addText(`${index + 1} / ${slideCount}`, {
      x: box.progressPanel.x + box.progressPanel.w - 1.44,
      y: box.progressPanel.y + 0.2,
      w: 1.2,
      h: 0.2,
      fontSize: 10,
      color: textSubtle,
      align: 'right',
      margin: 0,
    });
    slide.addShape(pptx.ShapeType.roundRect, {
      ...box.progressTrack,
      rectRadius: 0.09,
      line: { color: trackColor, width: 0.5 },
      fill: { color: trackColor },
    });
    const fillWidth = progressFillWidth(index, slideCount);
    if (fillWidth > 0) {
      slide.addShape(pptx.ShapeType.roundRect, {
        x: box.progressTrack.x,
        y: box.progressTrack.y,
        w: fillWidth,
        h: box.progressTrack.h,
        rectRadius: 0.09,
        line: { color: accent, transparency: 100 },
        fill: { color: accent },
      });
    }

    // 讲稿写入演讲者备注
    slide.addNotes(`讲述提示：${slideDraft.narration}`);
  });

  await pptx.writeFile({
    fileName,
    compression: true,
  });
}