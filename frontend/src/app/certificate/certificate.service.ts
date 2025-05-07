import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { environment } from '../../environments/environment'
import { certificateTemplate } from '../types';

@Injectable({
  providedIn: 'root'
})
export class CertificateService {

  private apiUrl = `${environment.apiUrl}/certificate`;
  constructor(private http: HttpClient) { }

  getCertificateTemplate(): Observable<certificateTemplate>{
    return this.http.get<certificateTemplate>(this.apiUrl)
  }
  UploadCertificateTemplate(certificate: certificateTemplate): Observable<certificateTemplate>{
    return this.http.post<certificateTemplate>(this.apiUrl, certificate)
  }
}
