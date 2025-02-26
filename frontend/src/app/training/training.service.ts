import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Training } from '../types';
import { lastValueFrom } from 'rxjs';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment.development';

@Injectable({
  providedIn: 'root'
})
export class TrainingService {
  private apiUrl = `${environment.apiUrl}/training`;

  constructor(private http: HttpClient) { }

  async saveTraining(content: Training): Promise<Training> {
    try {
      return await lastValueFrom(this.http.post<Training>(this.apiUrl, content));
    } catch (error) {
      throw error
    }
  }

  getAllTraining(): Observable<Training[]>
  {
    return this.http.get<Training[]>(this.apiUrl)
  }
  deleteTraining(id: number|undefined): Observable<void>{
   return this.http.delete<void>(this.apiUrl+id)
  }
}
