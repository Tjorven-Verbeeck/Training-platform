import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Router } from '@angular/router';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private apiUrl = `${environment.apiUrl}/auth`;

  constructor(private http: HttpClient, private router: Router) {}

  
  authenticate(username: string, password: string): Observable<string> {
    const credentials = { username, password };
    return this.http.post<string>(
      `${this.apiUrl}/login`,
      credentials,
      { responseType: 'text' as 'json' }  
    );
  }

  
  getUserData(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/user`);
  }

  
  logout(): void {
    this.http.post(`${this.apiUrl}/logout`, {}, { responseType: 'text' }).subscribe({
      next: (response) => {
        this.router.navigate(['/login']);
      },
      error: (err) => {
        console.error('Logout failed', err);
      }
    });
  }
  
  }
  
  

  
  

