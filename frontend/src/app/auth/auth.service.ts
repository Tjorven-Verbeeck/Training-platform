import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { lastValueFrom, Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Router } from '@angular/router';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private apiUrl =`${environment.apiUrl}/auth`; 

  constructor(private http: HttpClient, private router: Router) {}

  authenticate(username: string, password: string): Observable<any> {
    
    const credentials = { username, password };
    return this.http.post(this.apiUrl+"/login", credentials);
}
saveToken(token: string): void {
  localStorage.setItem('authToken', token);  
}


getToken(): string | null {
  return localStorage.getItem('authToken');
}


logout(): void {
  localStorage.removeItem('authToken');
  this.router.navigate(['/login']);
}


isAuthenticated(): boolean {
  return !!this.getToken();  
}

async getUserData(): Promise<any> {
  return await lastValueFrom(this.http.get<any>(`${this.apiUrl}/user`));
}
}
