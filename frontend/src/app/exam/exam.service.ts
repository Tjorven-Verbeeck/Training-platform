import { Injectable } from '@angular/core';
import { ExamDTO, ExamRequest, ExamResultDTO, SubmittedExamDTO } from '../types';
import { Observable, BehaviorSubject } from 'rxjs';
import { environment } from '../../environments/environment';
import { HttpClient } from '@angular/common/http';

@Injectable({
  providedIn: 'root'
})

export class ExamService {
  private apiUrl = `${environment.apiUrl}/exam`;

  languageChanged = new BehaviorSubject<string>(localStorage.getItem('selectedLang') || 'en');

  constructor(private http: HttpClient) { }

  generateExam(trainingId: number, userId: number): Observable<ExamDTO> {
    return this.http.post<any>(`${this.apiUrl}`, { trainingId, userId });
  }

  submitExam(submission: SubmittedExamDTO): Observable<ExamResultDTO> {
    return this.http.post<ExamResultDTO>(`${this.apiUrl}/grade`, submission);
  }

  requestExam(formData: ExamRequest): Observable<{ message: string }> {
    return this.http.post<{ message: string }>(`${this.apiUrl}/request`, formData);
  }

  requestMultiExams(formData: ExamRequest & { trainingIds: number[] }): Observable<{ message: string }> {
    return this.http.post<{ message: string }>(`${this.apiUrl}/multi-request`, formData);
  }

  requestBulkSkipperExams(formData: ExamRequest & { skipperIds: string[] }): Observable<{ message: string }> {
    return this.http.post<{ message: string }>(`${this.apiUrl}/bulk-skipper-request`, formData);
  }

}
