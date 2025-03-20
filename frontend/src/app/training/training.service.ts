import { Injectable } from '@angular/core';
import { Training } from '../types';
import { lastValueFrom } from 'rxjs';
import { environment } from '../../environments/environment';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ModuleDTO } from '../types';

@Injectable({
  providedIn: 'root'
})
export class TrainingService {
  private apiUrl = `${environment.apiUrl}/training`;

  constructor(private http: HttpClient) {}

  async saveTraining(formData: FormData): Promise<Training> {
    try {
      return await lastValueFrom(this.http.post<Training>(this.apiUrl, formData));
    } catch (error) {
      console.error("Error saving training:", error)
      throw new Error("Failed to save training")
    }
  }

  getAllTraining(): Observable<Training[]>
  {
    return this.http.get<Training[]>(this.apiUrl)
  }
  deleteTraining(id: number|undefined): Observable<void>{
   return this.http.delete<void>(this.apiUrl+"/"+id)
  }

  updateTraining(id: number | undefined, formData: FormData): Promise<void> {
    return fetch(`${environment.apiUrl}/training/${id}`, {
        method: 'PUT',
        body: formData
    }).then(response => {
        if (!response.ok) throw new Error('update training failed');
    });
  }
  getTrainingById(id: number | undefined): Promise<Training> {
    return fetch(`${environment.apiUrl}/training/${id}`).then(res => res.json());
  }

  getTraining(id: number): Observable<Training>{
    return this.http.get<Training>(this.apiUrl +"/"+id)
  }

  getModulesForTraining(trainingId: number): Observable<ModuleDTO[]> {
    return this.http.get<ModuleDTO[]>(`${environment.apiUrl}/module/all/${trainingId}`);
  }

  getActiveTrainingForUser(): Observable<Training[]> {
    return this.http.get<Training[]>(`${this.apiUrl}/active`);
  }
}
