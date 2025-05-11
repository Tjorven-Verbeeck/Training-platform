import { Injectable } from '@angular/core';
import { ExamDTO } from '../types';
import { lastValueFrom, Observable, BehaviorSubject } from 'rxjs';
import { environment } from '../../environments/environment';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { switchMap } from 'rxjs/operators';

@Injectable({
  providedIn: 'root'
})

export class ExamService {
  private apiUrl = `${environment.apiUrl}/exam`; // Use the environment API URL for the Exam endpoint

  languageChanged = new BehaviorSubject<string>(localStorage.getItem('selectedLang') || 'en');

  constructor(private http: HttpClient) {}

  private getHeaders(): HttpHeaders {
    const lang = localStorage.getItem('selectedLang') || 'en';
    return new HttpHeaders({ 'Accept-Language': lang });
  }

  // Generate an exam based on the training ID
  generateExam(trainingId: number, userId: number): Observable<ExamDTO> {
    // return this.languageChanged.pipe(
    //   switchMap(() => this.http.get<ExamDTO>(`${this.apiUrl}/generate/${trainingId}`, { headers: this.getHeaders() }))
    // );
    return this.http.post<any>(`${this.apiUrl}/generate`, {trainingId, userId});
  }

  // // Retrieve an exam by its ID
  // getExamById(id: number): Observable<Exam> {
  //   return this.languageChanged.pipe(
  //     switchMap(() => this.http.get<Exam>(`${this.apiUrl}/${id}`, { headers: this.getHeaders() }))
  //   );
  // }

  // // Retrieve all active exams for a user
  // getActiveExamsForUser(): Observable<Exam[]> {
  //   return this.languageChanged.pipe(
  //     switchMap(() => this.http.get<Exam[]>(`${this.apiUrl}/active`, { headers: this.getHeaders() }))
  //   );
  // }

  // // Update the language setting for the user
  // updateLanguage(lang: string) {
  //   localStorage.setItem('selectedLang', lang);
  //   this.languageChanged.next(lang);
  // }

  // // Example: Save or update exam data (if needed in your case)
  // async saveExam(formData: FormData): Promise<Exam> {
  //   try {
  //     return await lastValueFrom(this.http.post<Exam>(this.apiUrl, formData, { headers: this.getHeaders() }));
  //   } catch (error) {
  //     console.error("Error saving exam:", error);
  //     throw new Error("Failed to save exam");
  //   }
  // }
}
