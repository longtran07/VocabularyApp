export interface SessionDetail {
  session: {
    id: number;
    title: string;
    originalText: string;
    tags: string[];
    notes: string | null;
    estimatedDifficulty: number;
    createdAt: string;
    completedAt: string | null;
  };
  annotations: Annotation[];
  statistics: {
    totalWordCount: number;
    newWordsCount: number;
    estimatedReadingTime: number;
    averageDifficulty: number;
  };
}

export interface Annotation {
  startPosition: number;
  endPosition: number;
  selectedText: string;
  word: string;
  pronunciationIpa: string;
  vietnameseMeaning: string;
  highlightColor: string;
  personalDifficulty: number | null;
  annotationId: number;
}
