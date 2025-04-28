import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { SkipperDTO } from '../types';

@Injectable({
  providedIn: 'root'
})
export class SkipperService {

  private apiUrl = `${environment.apiUrl}/skipper/progress`;
  
  languageChanged = new BehaviorSubject<string>(localStorage.getItem('selectedLang') || 'en');

  constructor(private http: HttpClient) {}
  private getHeaders(): HttpHeaders {
    const lang = localStorage.getItem('selectedLang') || 'en';
    return new HttpHeaders({ 'Accept-Language': lang });
  }

  getFleetProducts(): Observable<string[]> {
    return this.http.get<string[]>(`${environment.apiUrl}/skipper/fleetproducts`, { headers: this.getHeaders() });
  }

  getAllSkipper(): Observable<SkipperDTO[]> {
    return this.http.get<SkipperDTO[]>(this.apiUrl, { headers: this.getHeaders() });
  }
}
