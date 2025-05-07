import { Injectable } from '@angular/core';
import { lastValueFrom, Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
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

  authenticateWithToken(token: string): Observable<string> {
    const tokenWithPlus = token.replace(/ /g, '+');//
    const encodedToken = encodeURIComponent(tokenWithPlus);//
    console.log('OORSPRONKELIJK:', token);//
    console.log('CORRECTIE+:', tokenWithPlus);//
    console.log('ENCODED: ', encodedToken);//
    return this.http.post<string>(
      `${this.apiUrl}/dongle-login`,
      encodedToken,
      { 
        headers: { 'Content-Type': 'text/plain' },
        responseType: 'text' as 'json' 
      }
    )
  }

  async getUserData(): Promise<any> {
    return await lastValueFrom(this.http.get<any>(`${this.apiUrl}/user`));
  }
  
  logout(): void {
    this.http.post(`${this.apiUrl}/logout`, {}, { responseType: 'text' }).subscribe({
      next: () => {
        this.router.navigate(['/login']);
      },
      error: (err) => {
        console.error('Logout failed', err);
      }
    });
  }
}
