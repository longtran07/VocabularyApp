export interface SessionSearchParams {
  page: number;
  size: number;
  content?: string;
  dateRange?: string;
  startDate?: string;
  endDate?: string;
  newWordCount?: number;
  tags?: string;
  sourceType?: string;
}
