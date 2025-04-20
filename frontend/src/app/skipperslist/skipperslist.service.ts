import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { SkipperDTO } from '../types';  // Adjust with your DTO import path

@Injectable({
  providedIn: 'root'
})
export class SkippersListService {

  private apiUrl = `${environment.apiUrl}/skippers`;

  constructor(private http: HttpClient) {}

  // Method to retrieve token from cookies
  getTokenFromCookies(): string | null {
    const name = 'token=';
    const decodedCookie = decodeURIComponent(document.cookie);
    const cookies = decodedCookie.split(';');
    console.log("toke = " + document.cookie);
    
    for (let i = 0; i < cookies.length; i++) {
      let c = cookies[i].trim();
      if (c.indexOf(name) === 0) {
        return c.substring(name.length, c.length);
      }
    }
    
    return null;  // Return null if token is not found
  }

  // Fetch skippers from backend and send token in the Authorization header
  getSkippers(): Observable<SkipperDTO[]> {
    let token = this.getTokenFromCookies();
    console.log("toke = " + token);  // Get token from cookies
    if (token) {
      console.error("No token found");
      return new Observable<SkipperDTO[]>();  // Handle the case where token is not found
    }

    token = "eyJhbGciOiJIUzI1NiJ9.eyJyb2xlIjoiU3VwcG9ydCIsIm5hbWUiOiJEZW1vIExhc3RuYW1lIiwicHJvZHVjdHMiOlsiVHJhY2twaWxvdCIsIkFJUyIsIkVDRElTIl0sInN1YiI6IlBFUjAwMTkxIiwiaWF0IjoxNzQ1MTU4Nzc5LCJleHAiOjE3NDUxNjIzNzl9.gh8R9PDKuM7l29kzkD8oHrZJSuq69EBwzDyQUS2Y9jk"

    const headers = new HttpHeaders({
      'Authorization': `Bearer ${token}`
    });

    return this.http.get<SkipperDTO[]>(this.apiUrl, { headers });
  }
}
