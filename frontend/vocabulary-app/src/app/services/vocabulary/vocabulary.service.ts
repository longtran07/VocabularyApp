import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ApiResponse } from '../../models/api-response';
import { PageResponse } from '../../models/page-response';
import { VocabularySearchParams, Vocabulary } from '../../models/vocabulary.model';


@Injectable({
  providedIn: 'root'
})
export class VocabularyService {
  private apiUrl = 'http://localhost:8998/api/vocabulary';

  constructor(private http: HttpClient) {}

  searchVocabulary(params: VocabularySearchParams): Observable<ApiResponse<PageResponse<Vocabulary>>> {
    let httpParams = new HttpParams()
      .set('page', params.page.toString())
      .set('size', params.size.toString());

    if (params.content) {
      httpParams = httpParams.set('content', params.content);
    }
    if (params.wordType) {
      httpParams = httpParams.set('wordType', params.wordType);
    }
    if (params.difficultyLevel !== undefined) {
      httpParams = httpParams.set('difficultyLevel', params.difficultyLevel.toString());
    }
    if (params.minOccurrences !== undefined) {
      httpParams = httpParams.set('minOccurrences', params.minOccurrences.toString());
    }
    if (params.maxOccurrences !== undefined) {
      httpParams = httpParams.set('maxOccurrences', params.maxOccurrences.toString());
    }

    return this.http.get<ApiResponse<PageResponse<Vocabulary>>>(
      `${this.apiUrl}/search`,
      { params: httpParams }
    );
  }

  deleteVocabulary(id: number): Observable<ApiResponse<any>> {
    return this.http.delete<ApiResponse<any>>(`${this.apiUrl}/${id}`);
  }

  bulkDelete(ids: number[]): Observable<ApiResponse<any>> {
    return this.http.post<ApiResponse<any>>(`${this.apiUrl}/bulk-delete`, { ids });
  }
}
