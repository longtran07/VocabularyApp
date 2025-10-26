export interface Vocabulary {
  vocabularyId: number;
  word: string;
  wordType: string | null;
  primaryMeaning: string | null;
  allMeanings: string[];
  pronunciationIpa: string | null;
  difficultyLevel: number;
  totalOccurrences: number;
}

export interface VocabularySearchParams {
  page: number;
  size: number;
  content?: string;
  wordType?: string;
  difficultyLevel?: number;
  minOccurrences?: number;
  maxOccurrences?: number;
}
