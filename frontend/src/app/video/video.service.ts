import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class VideoService {
  private baseUrl = `${environment.apiUrl}/videos`;

  constructor(private http: HttpClient) {}

  uploadVideo(file: File): Observable<any> {
    const formData = new FormData();
    formData.append('video', file, file.name);

    return this.http.post(`${this.baseUrl}/upload`, formData, {
      headers: new HttpHeaders(),
      observe: 'events',
      reportProgress: true
    });
  }
}
