import { Injectable } from '@angular/core';
import { Training } from '../types';
import { lastValueFrom, Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { HttpClient, HttpHeaders } from '@angular/common/http';

@Injectable({
  providedIn: 'root'
})
export class TrainingService {
  private apiUrl = `${environment.apiUrl}/training`;

  constructor(private http: HttpClient) {}

  private getHeaders(language?: string): HttpHeaders {
    const lang = language || localStorage.getItem('language') || 'en'; // Default to stored language or 'en'
    return new HttpHeaders({ 'Accept-Language': lang });
  }
  

  async saveTraining(formData: FormData): Promise<Training> {
    try {
      return await lastValueFrom(this.http.post<Training>(this.apiUrl, formData, { headers: this.getHeaders() }));
    } catch (error) {
      console.error("Error saving training:", error);
      throw new Error("Failed to save training");
    }
  }

  getAllTraining(language: string): Observable<Training[]> {
    return this.http.get<Training[]>(this.apiUrl, { headers: this.getHeaders(language) });
  }
  

  deleteTraining(id: number | undefined): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`, { headers: this.getHeaders() });
  }

  async updateTraining(id: number | undefined, formData: FormData): Promise<void> {
    try {
      await lastValueFrom(this.http.put<void>(`${this.apiUrl}/${id}`, formData, { headers: this.getHeaders() }));
    } catch (error) {
      console.error("Error updating training:", error);
      throw new Error("Failed to update training");
    }
  }

  async getTrainingById(id: number | undefined): Promise<Training> {
    try {
      return await lastValueFrom(this.http.get<Training>(`${this.apiUrl}/${id}`, { headers: this.getHeaders() }));
    } catch (error) {
      console.error("Error fetching training by ID:", error);
      throw new Error("Failed to fetch training data");
    }
  }

  getTraining(id: number): Observable<Training> {
    return this.http.get<Training>(`${this.apiUrl}/${id}`, { headers: this.getHeaders() });
  }

  getActiveTrainingForUser(): Observable<Training[]> {
    return this.http.get<Training[]>(`${this.apiUrl}/active`, { headers: this.getHeaders() });
  }
}
