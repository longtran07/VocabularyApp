import { HttpClient } from "@angular/common/http";
import { Observable } from "rxjs";
import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class TextReaderService {
    private API_BASE = 'http://localhost:8080/api'; // base URL backend (thay đổi nếu cần)

    constructor(private http: HttpClient) { }

    // Tìm nghĩa từ điển
    lookupDictionary(word: string): Observable<any> {
        return this.http.get<any>(`${this.API_BASE}/dictionary/${encodeURIComponent(word)}`);
    }

    // Lưu annotation (POST /api/annotations)
    saveAnnotation(annotationData: any): Observable<any> {
        return this.http.post<any>(`${this.API_BASE}/annotations`, annotationData);
    }

    // Lấy annotation session (GET /api/annotations/sessions/{sessionId})
    getAnnotations(sessionId: number): Observable<any[]> {
        return this.http.get<any[]>(`${this.API_BASE}/annotations/sessions/${sessionId}`);
    }

    // Xoá annotation (DELETE /api/annotations/{id})
    deleteAnnotation(annotationId: number): Observable<void> {
        return this.http.delete<void>(`${this.API_BASE}/annotations/${annotationId}`);
    }

    // Tạo session đọc mới (POST /api/sessions/create)
    createSession(sessionData: any): Observable<any> {
        return this.http.post<any>(`${this.API_BASE}/sessions/create`, sessionData);
    }

    // Lấy session chi tiết (GET /api/sessions/{id})
    getSession(sessionId: number): Observable<any> {
        return this.http.get<any>(`${this.API_BASE}/sessions/${sessionId}`);
    }

    // Gọi lấy phát âm
    getPronunciation(vocabularyId: number): Observable<any> {
        return this.http.get<any>(`${this.API_BASE}/vocabulary/${vocabularyId}/pronunciation`);
    }
}