import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Assignment,  ExamResultDetailsDTO,  SkipperDTO, Training } from '../types';

@Injectable({
  providedIn: 'root'
})
export class SkipperService {

  private apiUrl = `${environment.apiUrl}/fleet`;
  
  languageChanged = new BehaviorSubject<string>(localStorage.getItem('selectedLang') || 'en');

  constructor(private http: HttpClient) {}
  
  getFleetProducts(): Observable<string[]> {
    return this.http.get<string[]>(`${this.apiUrl}/products`);
  }

  getAllSkipper(): Observable<SkipperDTO[]> {
    return this.http.get<SkipperDTO[]>(`${this.apiUrl}/progress`);
  }

  assignTrainings(userId: string, trainingIds: string[]): Observable<string> {
    const payload = { userId, trainingIds };
    return this.http.post<string>(this.apiUrl + "/assign", payload, {responseType: 'text' as 'json'});
  }

  assignSkippers(trainingId: string, userIds: string[]) {
    const payload = { trainingId, userIds };
    return this.http.post<string>(this.apiUrl + "/bulkassign", payload, {responseType: 'text' as 'json'});
  }

  getAllAssignmentForUser(id: string): Observable<Assignment[]>{
    return this.http.get<Assignment[]>(this.apiUrl+ "/assign/" + id)
  }
  
  getAllUserForTraining(id: string): Observable<Assignment[]>{
    return this.http.get<Assignment[]>(this.apiUrl+ "/bulkassign/" + id)
  }

  getExamResults(userId: string): Observable<ExamResultDetailsDTO[]> {
    return this.http.get<ExamResultDetailsDTO[]>(`${this.apiUrl}/skipper/${userId}/results`);
  }
}
