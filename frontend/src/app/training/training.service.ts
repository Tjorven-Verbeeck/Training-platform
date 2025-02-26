import { Injectable } from '@angular/core';
import { environment } from '../../environments/environment';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { training } from '../types';

@Injectable({
  providedIn: 'root'
})
export class TrainingService {
  private apiUrl = `${environment.apiUrl}/training`;

  constructor(private http: HttpClient) {}

  uploadTrainingImage(trainingId: number, imageFile: File): Observable<string> {
    const formData = new FormData();
    formData.append('imageFile', imageFile);

    return this.http.post(`${this.apiUrl}/${trainingId}/uploadImage`, formData, { responseType: 'text' });
  }

  getAllTraining(): Observable<training[]>
  {
    return this.http.get<training[]>(this.apiUrl)
  }
  deleteTraining(id: number|undefined): Observable<void>{
   return this.http.delete<void>(this.apiUrl+id)
  }
}
