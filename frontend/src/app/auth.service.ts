import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private apiUrl = 'http://localhost:8080/api/auth/login'; // Adjust the URL to your Spring Boot backend

  constructor(private http: HttpClient) {}

  authenticate(username: string, password: string): Observable<any> {
    // Make the request to your backend
    const credentials = { username, password };
    return this.http.post(this.apiUrl, credentials);
}
}
