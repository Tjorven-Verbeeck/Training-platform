import { Injectable } from '@angular/core';
import { Training } from '../types';
import { lastValueFrom, Observable, BehaviorSubject } from 'rxjs';
import { environment } from '../../environments/environment';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { switchMap } from 'rxjs/operators';

@Injectable({
  providedIn: 'root'
})

export class TrainingService {
  private apiUrl = `${environment.apiUrl}/training`;
  public imagePreviewUrl?: string  = '';
  
  languageChanged = new BehaviorSubject<string>(localStorage.getItem('selectedLang') || 'en');

  constructor(private http: HttpClient) {}
  private getHeaders(): HttpHeaders {
    const lang = localStorage.getItem('selectedLang') || 'en';
    return new HttpHeaders({ 'Accept-Language': lang });
  }
  
  async saveTraining(formData: FormData): Promise<Training> { 
    try {
      console.log("FormData before send:", formData);
      return await lastValueFrom(this.http.post<Training>(this.apiUrl, formData));
    } catch (error) {
      console.error("Error saving training:", error);
      throw new Error("Failed to save training");
    }
  }

  getAllTraining(): Observable<Training[]> {
    return this.http.get<Training[]>(this.apiUrl, { headers: this.getHeaders() });
  }

  deleteTraining(id: number | undefined): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`, { headers: this.getHeaders() });
  }

  async updateTraining(id: number | undefined, formData: FormData): Promise<void> {
    try {
      await lastValueFrom(this.http.put<void>(`${this.apiUrl}/${id}`, formData,{ headers: this.getHeaders() }));
    } catch (error) {
      console.error("Error updating training:", error);
      throw new Error("Failed to update training");
    }
  }

   getActiveTrainingById(id: number | undefined): Observable<Training> {
    
    try {
      return this.languageChanged.pipe(
        switchMap((lang) =>  this.http.get<Training>(`${this.apiUrl}/active/${id}`, { headers: this.getHeaders() }))
      );
    } catch (error) {
      console.error("Error fetching training by ID:", error);
      throw new Error("Failed to fetch training data");
    }
  }

  async getTraining(id: number, Number: NumberConstructor): Promise<Training> {
    return await lastValueFrom(this.http.get<Training>(`${this.apiUrl}/${id}`, { headers: this.getHeaders() }));
  }
  
  getActiveTrainingForUser(): Observable<Training[]> {
    return this.languageChanged.pipe(
      switchMap(() => this.http.get<Training[]>(`${this.apiUrl}/active`, { headers: this.getHeaders() }))
    );
  }

  generatePreview(file: File | undefined): void {
    if (file) {
      const reader = new FileReader();
      reader.readAsDataURL(file);
      reader.onload = () => {
        this.imagePreviewUrl = reader.result as string;
        }
      } else {
      this.imagePreviewUrl = '';
    }
  }
  
  updateLanguage(lang: string) {
    localStorage.setItem('selectedLang', lang);
    this.languageChanged.next(lang);
  }
}

