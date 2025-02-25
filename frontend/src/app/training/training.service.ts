import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { environment } from '../../environments/environment';
import { Training } from '../types';
import { lastValueFrom } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class TrainingService {
  private apiUrl = `${environment.apiUrl}/training`;

  constructor(private http: HttpClient) { }

  async saveTraining(content: Training): Promise<Training> {
      return lastValueFrom(this.http.post<Training>(this.apiUrl, { content }));
    }
}
