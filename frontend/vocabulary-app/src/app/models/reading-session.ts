export interface Session {
  id: number;
  title: string;
  status: string | null;
  isEditable: boolean;
  totalWordCount: number | null;
  newWordsCount: number;
  sessionDate: string; // format: 'YYYY-MM-DD'
  createdAt: string;   // format: 'YYYY-MM-DDTHH:mm:ss'
  notes: string | null;
}
