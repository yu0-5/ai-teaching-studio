export type MessageRole = 'assistant' | 'user';

export interface SlideDraftCard {
  id: number;
  title: string;
  objective: string;
  bullets: string[];
  narration: string;
  visual: string;
}

export interface OutlineArtifact {
  kind: 'outline';
  anchorId: string;
  title: string;
  description: string;
  items: SlideOutlineItem[];
}

export interface SlidesArtifact {
  kind: 'slides';
  anchorId: string;
  title: string;
  description: string;
  slides: SlideDraftCard[];
}

export interface RevisionArtifact {
  kind: 'revision';
  anchorId: string;
  title: string;
  description: string;
  target: string;
  changes: string[];
}

export interface DeliverableArtifact {
  kind: 'deliverable';
  anchorId: string;
  title: string;
  description: string;
  fileName: string;
  format: 'pptx' | 'docx' | 'html';
  downloadUrl?: string;
  previewUrl?: string;
  slideCount: number;
  updatedAt: string;
  sourceLabel: string;
}

export type ChatArtifact = OutlineArtifact | SlidesArtifact | RevisionArtifact | DeliverableArtifact;

export type ComposerSelectionKind =
  | 'outline-summary'
  | 'slide-objective'
  | 'slide-bullet'
  | 'slide-narration'
  | 'slide-visual';

export interface ComposerSelection {
  id: string;
  anchorId: string;
  label: string;
  text: string;
  instruction?: string;
  instructionConfirmed?: boolean;
  kind: ComposerSelectionKind;
  slideId?: number;
  itemIndex?: number;
}

export type ComposerAttachmentKind = 'image' | 'document' | 'other';

export interface ComposerAttachment {
  id: string;
  name: string;
  sizeLabel: string;
  mimeType: string;
  kind: ComposerAttachmentKind;
  previewUrl?: string;
}

export interface ChatMessage {
  id: number;
  role: MessageRole;
  text: string;
  meta: string;
  status?: 'sent' | 'generating';
  artifacts?: ChatArtifact[];
  attachments?: ComposerAttachment[];
}

export interface LessonBrief {
  title: string;
  subject: string;
  grade: string;
  duration: string;
  scenario: string;
  goals: string[];
  notes: string;
}

export interface SlideOutlineItem {
  id: number;
  title: string;
  summary: string;
  duration: string;
  tone: string;
}

export interface TemplateTheme {
  id: string;
  name: string;
  category: string;
  description: string;
  accent: string;
  preview: string;
  tags: string[];
}

export interface InsightMetric {
  label: string;
  value: string;
  detail: string;
}

export interface RecentDeck {
  id: string;
  title: string;
  subject: string;
  status: string;
  updatedAt: string;
  slides: string;
  focus: string;
}

export interface ChatSectionNavItem {
  id: string;
  label: string;
  meta: string;
}
