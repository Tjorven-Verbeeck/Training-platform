import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class VideoService {
  private baseUrl = 'http://localhost:8080/videos';

  constructor(private http: HttpClient) {}

  // Upload video file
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
