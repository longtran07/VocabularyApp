// src/app/models/text-reader.model.ts

export interface ReadingSession {
  id: number;
  userId?: number;             // Có thể có hoặc không tuỳ backend trả
  title: string;
  originalText: string;
  textSource?: string;
  textLanguage?: string;       // Ví dụ "en"
  totalWordCount?: number;
  newWordsCount?: number;
  estimatedDifficulty?: number;
  readingDurationMinutes?: number;
  sessionDate?: string;        // ISO date string
  createdAt?: string;          // ISO datetime string
  updatedAt?: string;
  notes?: string;
  tags?: string;

  annotations?: TextAnnotation[];  // Quan hệ 1-n (không bắt buộc)
}

export interface TextAnnotation {
  id: number;
  readingSessionId?: number;
  vocabularyId?: number;
  wordDefinitionId?: number;
  startPosition: number;
  endPosition: number;
  selectedText: string;
  contextBefore?: string;
  contextAfter?: string;
  sentenceContext?: string;
  paragraphNumber?: number;
  annotationNote?: string;
  personalDifficulty?: number;
  highlightColor?: string;    // ví dụ "yellow"
  firstEncounter?: boolean;
  confidenceLevel?: number;
  annotationTimestamp?: string;  // ISO datetime string

  // Có thể mở rộng thêm các trường liên quan đến vocabulary hoặc definition nếu cần
  vocabulary?: Vocabulary;
  wordDefinition?: WordDefinition;
}

export interface Vocabulary {
  id: number;
  word: string;
  wordLowercase: string;
  wordType?: string;
  wordFamily?: string;
  pronunciationIpa?: string;
  pronunciationSimple?: string;
  audioUrl?: string;
  difficultyLevel?: number;
  frequencyRank?: number;
  cefrLevel?: string;
  totalOccurrences?: number;
  firstEncounteredDate?: string;  // ISO date string
  lastSeenDate?: string;           // ISO date string
  createdAt?: string;
  updatedAt?: string;

  definitions?: WordDefinition[];
}

export interface WordDefinition {
  id: number;
  vocabularyId?: number;
  definitionVietnamese: string;
  definitionEnglish?: string;
  definitionType?: string;      // "user" hoặc từ hệ thống
  partOfSpeech?: string;
  exampleSentence?: string;
  exampleTranslation?: string;
  exampleSource?: string;
  usageNote?: string;
  synonyms?: string;
  antonyms?: string;
  isPrimary?: boolean;
  usageFrequency?: number;
  createdAt?: string;
  updatedAt?: string;
}

export interface User {
  id: number;
  username: string;
  email?: string;
  fullName?: string;
  preferredLanguage?: string;
  timezone?: string;
  isActive?: boolean;
  createdAt?: string;
  updatedAt?: string;
}
