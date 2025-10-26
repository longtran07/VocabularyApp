import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { SessionSearchParams } from '../../models/session-search-params';
import { ApiResponse } from '../../models/api-response';
import { PageResponse } from '../../models/page-response';
import { Session } from '../../models/reading-session';
import { SessionDetail } from '../../models/session-detail.model';
@Injectable({
  providedIn: 'root'
})
export class SessionService {
  private apiUrl = 'http://localhost:8998/api/sessions';

  constructor(private http: HttpClient) {}

  searchSessions(params: SessionSearchParams): Observable<ApiResponse<PageResponse<Session>>> {
    let httpParams = new HttpParams()
      .set('page', params.page.toString())
      .set('size', params.size.toString());

    // Chỉ thêm params khi có giá trị
    if (params.content) {
      httpParams = httpParams.set('content', params.content);
    }
    if (params.dateRange) {
      httpParams = httpParams.set('dateRange', params.dateRange);
    }
    if (params.startDate) {
      httpParams = httpParams.set('startDate', params.startDate);
    }
    if (params.endDate) {
      httpParams = httpParams.set('endDate', params.endDate);
    }
    if (params.newWordCount !== undefined) {
      httpParams = httpParams.set('newWordCount', params.newWordCount.toString());
    }
    if (params.tags) {
      httpParams = httpParams.set('tags', params.tags);
    }
    if (params.sourceType) {
      httpParams = httpParams.set('sourceType', params.sourceType);
    }

    return this.http.get<ApiResponse<PageResponse<Session>>>(
      `${this.apiUrl}/search`,
      { params: httpParams }
    );
  }

  getSessionDetail(sessionId: number): Observable<ApiResponse<SessionDetail>> {
  return this.http.get<ApiResponse<SessionDetail>>(
    `${this.apiUrl}/${sessionId}/full`
  );
}

}
