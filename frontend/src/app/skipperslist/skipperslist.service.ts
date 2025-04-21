import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { BehaviorSubject, Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { SkipperDTO } from '../types';  // Adjust with your DTO import path

@Injectable({
  providedIn: 'root'
})
export class SkippersListService {

  private apiUrl = `${environment.apiUrl}/skippers`;

  languageChanged = new BehaviorSubject<string>(localStorage.getItem('selectedLang') || 'en');

  constructor(private http: HttpClient) {}
  private getHeaders(): HttpHeaders {
    const lang = localStorage.getItem('selectedLang') ||  'en';
    return new HttpHeaders({ 'Accept-Language': lang });
  }

  getAllSkipper(): Observable<SkipperDTO[]> {
    return this.http.get<SkipperDTO[]>(this.apiUrl, { headers: this.getHeaders() });
  }
}
