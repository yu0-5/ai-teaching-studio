import PptxGenJS from 'pptxgenjs';
import type { LessonBrief, SlideDraftCard, SlideOutlineItem } from '@/types/studio';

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
  const pptx = new PptxGenJS();
  const accent = normalizeHexColor(templateAccent);
  const textMain = '1D1D1D';
  const textSubtle = '6B6B6B';
  const borderColor = 'E6E0D7';
  const panelBg = 'FFFDFC';

  pptx.layout = 'LAYOUT_WIDE';
  pptx.author = '智能课件工作台';
  pptx.company = '智能课件工作台';
  pptx.subject = lessonBrief.subject;
  pptx.title = heading;

  slideDrafts.forEach((slideDraft) => {
    const slide = pptx.addSlide();
    const slideOutline = outline.find((item) => item.id === slideDraft.id);

    slide.background = { color: 'F7F4EE' };
    slide.addShape(pptx.ShapeType.rect, {
      x: 0,
      y: 0,
      w: 13.333,
      h: 0.28,
      line: { color: accent, transparency: 100 },
      fill: { color: accent },
    });

    slide.addText(lessonBrief.subject || '教学课件', {
      x: 0.65,
      y: 0.45,
      w: 3.8,
      h: 0.24,
      fontSize: 11,
      color: textSubtle,
      bold: true,
    });

    slide.addText(slideDraft.title, {
      x: 0.65,
      y: 0.82,
      w: 7.2,
      h: 0.46,
      fontSize: 24,
      bold: true,
      color: textMain,
      fit: 'shrink',
    });

    slide.addText(slideDraft.objective, {
      x: 0.65,
      y: 1.38,
      w: 7.2,
      h: 0.56,
      fontSize: 12,
      color: textSubtle,
      fit: 'shrink',
    });

    slide.addShape(pptx.ShapeType.roundRect, {
      x: 0.65,
      y: 2.1,
      w: 7.55,
      h: 4.65,
      line: { color: borderColor, width: 1 },
      fill: { color: panelBg },
    });

    slide.addText('页面内容', {
      x: 0.92,
      y: 2.34,
      w: 1.5,
      h: 0.2,
      fontSize: 10,
      color: textSubtle,
      bold: true,
    });

    slide.addText(slideDraft.bullets.map((bullet) => '• ' + bullet).join('\n'), {
      x: 0.92,
      y: 2.75,
      w: 6.98,
      h: 3.68,
      fontSize: 15,
      color: textMain,
      valign: 'top',
      fit: 'shrink',
    });

    slide.addShape(pptx.ShapeType.roundRect, {
      x: 8.45,
      y: 1.32,
      w: 4.2,
      h: 1.35,
      line: { color: borderColor, width: 1 },
      fill: { color: 'FFFFFF' },
    });
    slide.addText('课堂节奏', {
      x: 8.72,
      y: 1.58,
      w: 1.5,
      h: 0.2,
      fontSize: 10,
      color: textSubtle,
      bold: true,
    });
    slide.addText(slideOutline?.duration ?? lessonBrief.duration, {
      x: 8.72,
      y: 1.93,
      w: 3.1,
      h: 0.28,
      fontSize: 18,
      color: textMain,
      bold: true,
    });
    slide.addText(slideOutline?.tone ?? lessonBrief.scenario, {
      x: 8.72,
      y: 2.28,
      w: 3.2,
      h: 0.22,
      fontSize: 10,
      color: textSubtle,
      fit: 'shrink',
    });

    slide.addShape(pptx.ShapeType.roundRect, {
      x: 8.45,
      y: 2.95,
      w: 4.2,
      h: 1.7,
      line: { color: borderColor, width: 1 },
      fill: { color: 'FFFFFF' },
    });
    slide.addText('讲述提示', {
      x: 8.72,
      y: 3.18,
      w: 1.6,
      h: 0.2,
      fontSize: 10,
      color: textSubtle,
      bold: true,
    });
    slide.addText(slideDraft.narration, {
      x: 8.72,
      y: 3.5,
      w: 3.45,
      h: 0.9,
      fontSize: 11,
      color: textMain,
      fit: 'shrink',
    });

    slide.addShape(pptx.ShapeType.roundRect, {
      x: 8.45,
      y: 4.9,
      w: 4.2,
      h: 1.85,
      line: { color: accent, width: 1 },
      fill: { color: 'FEFCF7' },
    });
    slide.addText('视觉提示', {
      x: 8.72,
      y: 5.14,
      w: 1.6,
      h: 0.2,
      fontSize: 10,
      color: textSubtle,
      bold: true,
    });
    slide.addText(slideDraft.visual, {
      x: 8.72,
      y: 5.46,
      w: 3.45,
      h: 1.02,
      fontSize: 11,
      color: textMain,
      fit: 'shrink',
    });

    slide.addText(`${slideDraft.id}`.padStart(2, '0'), {
      x: 12.02,
      y: 0.48,
      w: 0.7,
      h: 0.2,
      fontSize: 11,
      color: textSubtle,
      align: 'right',
    });
  });

  await pptx.writeFile({
    fileName,
    compression: true,
  });
}
