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

  getCertificateTemplate(): Observable<Blob>{
    return this.http.get(this.apiUrl + "/template", { responseType: 'blob' })
  }
  UploadCertificateTemplate(certificate: FormData): Observable<Blob>{
    return this.http.post(this.apiUrl + "/upload", certificate, {
      responseType: 'blob'
    })
  }
}
