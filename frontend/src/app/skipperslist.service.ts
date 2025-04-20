import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { SkipperDTO } from './types';

@Injectable({
  providedIn: 'root'
})
export class SkippersListService {

  private apiUrl = '/api/skippers';  // URL for the skippers endpoint

  constructor(private http: HttpClient) {}

  // Call the backend to fetch skippers based on credentials
  getSkippers(credentials: { username: string; password: string }): Observable<SkipperDTO[]> {
    return this.http.post<SkipperDTO[]>(this.apiUrl, credentials);
  }
}
