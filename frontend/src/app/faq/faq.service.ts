import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Faq } from '../types';

@Injectable({
  providedIn: 'root'
})

export class FaqService {

  private apiUrl = `${environment.apiUrl}/faq`;

  constructor(private http: HttpClient) {}

  private getHeaders(): HttpHeaders {
    const lang = localStorage.getItem('selectedLang') || 'en';
    return new HttpHeaders({ 'Accept-Language': lang });
  }

  getAllFaqs(): Observable<Faq[]> {
    return this.http.get<Faq[]>(this.apiUrl, {
      headers: this.getHeaders()
    });
  }

  createFaq(faq: Faq): Observable<Faq> {
    return this.http.post<Faq>(this.apiUrl, faq, {
      headers: this.getHeaders()
    });
  }

  deleteFaq(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`, {
      headers: this.getHeaders()
    });
  }

  updateFaq(id: number, faq: Faq): Observable<Faq> {
    return this.http.put<Faq>(`${this.apiUrl}/${id}`, faq);
  }
}
