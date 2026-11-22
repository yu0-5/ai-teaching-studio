import { jsonBody, request } from '@/api/client';
import type {
  ChatMessage,
  ComposerSelection,
  InsightMetric,
  LessonBrief,
  RecentDeck,
  SlideDraftCard,
  SlideOutlineItem,
  TemplateTheme,
} from '@/types/studio';

export interface UserSummary {
  id: number;
  name: string;
  email: string;
}

export interface LoginResponse {
  token: string;
  user: UserSummary;
}

export interface MeResponse extends UserSummary {
  profileCompletion: number;
}

export interface ProfileResponse {
  name: string;
  role: string;
  school: string;
  city: string;
  email: string;
  phone: string;
  bio: string;
  subject: string;
  gradeBand: string;
  templatePreference: string;
  collaborationStyle: string;
  weeklyGoal: string;
  profileCompletion: number;
}

export type UpdateProfilePayload = Omit<ProfileResponse, 'profileCompletion'>;

export interface DeckSnapshotResponse {
  lessonBrief: LessonBrief;
  outline: SlideOutlineItem[];
  slideDrafts: SlideDraftCard[];
  messages: ChatMessage[];
  metrics: InsightMetric[];
  activeTemplateId: string;
  recentDeckItem: RecentDeck;
}

export interface SendMessageResponse {
  assistantMessage: ChatMessage;
  snapshot: DeckSnapshotResponse;
  recentDeckItem: RecentDeck;
}

export interface FileUploadResponse {
  id: string;
  name: string;
  sizeLabel: string;
  mimeType: string;
  kind: 'image' | 'document' | 'other';
  previewUrl?: string;
  downloadUrl: string;
}

export function login(email: string, password: string) {
  return request<LoginResponse>('/api/auth/login', {
    method: 'POST',
    body: jsonBody({ email, password }),
  });
}

export function register(payload: { name: string; email: string; password: string; emailCode?: string }) {
  return request<LoginResponse>('/api/auth/register', {
    method: 'POST',
    body: jsonBody(payload),
  });
}

export function getMe() {
  return request<MeResponse>('/api/auth/me');
}

export function getProfile() {
  return request<ProfileResponse>('/api/profile/me');
}

export function updateProfile(payload: UpdateProfilePayload) {
  return request<ProfileResponse>('/api/profile/me', {
    method: 'PUT',
    body: jsonBody(payload),
  });
}

export function listTemplates() {
  return request<TemplateTheme[]>('/api/templates');
}

export function listRecentDecks() {
  return request<RecentDeck[]>('/api/decks/recent');
}

export function createDeck(payload: { title?: string; subject?: string; templateId?: string }) {
  return request<DeckSnapshotResponse>('/api/decks', {
    method: 'POST',
    body: jsonBody(payload),
  });
}

export function getDeck(deckId: string) {
  return request<DeckSnapshotResponse>(`/api/decks/${deckId}`);
}

export function deleteDeck(deckId: string) {
  return request<void>(`/api/decks/${deckId}`, {
    method: 'DELETE',
  });
}

export function batchDeleteDecks(deckIds: string[]) {
  return request<void>('/api/decks/batch-delete', {
    method: 'POST',
    body: jsonBody({ deckIds }),
  });
}

export function sendDeckMessage(
  deckId: string,
  payload: {
    prompt: string;
    displayText?: string;
    selectedBlocks?: ComposerSelection[];
    attachmentIds?: string[];
    requirements?: Array<{ label: string; value: string }>;
  },
) {
  return request<SendMessageResponse>(`/api/decks/${deckId}/messages`, {
    method: 'POST',
    body: jsonBody(payload),
  });
}

export function recordDeckExport(deckId: string, format: 'pptx' | 'docx' | 'html' = 'pptx', sourceLabel?: string) {
  return request<RecentDeck>(`/api/decks/${deckId}/exports`, {
    method: 'POST',
    body: jsonBody({ format, sourceLabel }),
  });
}

export function uploadFile(file: File) {
  const formData = new FormData();
  formData.append('file', file);
  return request<FileUploadResponse>('/api/files', {
    method: 'POST',
    body: formData,
  });
}
