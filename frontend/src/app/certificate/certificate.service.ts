import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { environment } from '../../environments/environment'
import { certificateTemplate } from '../types';

@Injectable({
  providedIn: 'root'
})
export class CertificateService {

  languageChanged = new BehaviorSubject<string>(localStorage.getItem('selectedLang') || 'en');
  private apiUrl = `${environment.apiUrl}/certificate`;
  constructor(private http: HttpClient) { }
  private getHeaders(): HttpHeaders {
    const lang = localStorage.getItem('selectedLang') || 'en';
    return new HttpHeaders({ 'Accept-Language': lang });
  }

  getCertificateTemplate(): Observable<Blob>{
    return this.http.get(this.apiUrl + "/template"  , { responseType: 'blob' })
  }
  UploadCertificateTemplate(certificate: FormData): Observable<Blob>{
    return this.http.post(this.apiUrl+ "/template" , certificate, {
      responseType: 'blob'
    })
  }

  
  createCertificate(examId: number): Observable<Blob>{
  
    return this.http.post(this.apiUrl , examId, {
      responseType: 'blob',
      headers: this.getHeaders()
    })
  }
  getAllCertificates(): Observable<{ trainingId: number, lang: string, pdf: string }[]> {
  return this.http.get<{ trainingId: number, lang: string, pdf: string }[]>(this.apiUrl);
}

}
