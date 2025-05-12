import { Injectable } from '@angular/core';
import { ExamDTO, ExamResultDTO, SubmittedExamDTO } from '../types';
import { lastValueFrom, Observable, BehaviorSubject } from 'rxjs';
import { environment } from '../../environments/environment';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { switchMap } from 'rxjs/operators';

@Injectable({
  providedIn: 'root'
})

export class ExamService {
  private apiUrl = `${environment.apiUrl}/exam`;

  languageChanged = new BehaviorSubject<string>(localStorage.getItem('selectedLang') || 'en');

  constructor(private http: HttpClient) {}

  private getHeaders(): HttpHeaders {
    const lang = localStorage.getItem('selectedLang') || 'en';
    return new HttpHeaders({ 'Accept-Language': lang });
  }

  generateExam(trainingId: number, userId: number): Observable<ExamDTO> {
    return this.http.post<any>(`${this.apiUrl}`, {trainingId, userId});
  }

  submitExam(submission: SubmittedExamDTO): Observable<ExamResultDTO> {
    return this.http.post<ExamResultDTO>(`${this.apiUrl}/grade`, submission);
  }

}
