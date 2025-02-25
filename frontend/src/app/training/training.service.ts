import { Injectable } from '@angular/core';
import { environment } from '../../environments/environment';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class TrainingService {
  private apiUrl = `localhost:4200${environment.apiUrl}/training`;

  constructor(private http: HttpClient) {}

  uploadTrainingImage(trainingId: number, file: File): Observable<string> {
    const formData = new FormData();
    formData.append('file', file);
    
    return this.http.post(`${this.apiUrl}/${trainingId}/uploadImage`, formData, { responseType: 'text' });
  }
}
