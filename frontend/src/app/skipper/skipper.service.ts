import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { SkipperDTO, Training } from '../types';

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

  assignTrainings(userId: string ,trainingIds: string[]): Observable<Training[]>{
    const payload = { userId, trainingIds };
    console.log(payload)
    return this.http.post<Training[]>(this.apiUrl+ "/assign", payload)
  }

}
