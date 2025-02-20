import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { environment } from '../environments/environment';
import { lastValueFrom, Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class TestService {
  private apiUrl = `${environment.apiUrl}/test`;

  constructor(private http: HttpClient) {}

  async getTestData(): Promise<TestMessage[]> {
    return lastValueFrom(this.http.get<any[]>(this.apiUrl)); 
  }

  async saveMessage(content: string): Promise<TestMessage> {
    return lastValueFrom(this.http.post<TestMessage>(this.apiUrl, { content }));
  }

  // banner
  async saveImage(content: string): Promise<TestImage> {
    return lastValueFrom(this.http.post<TestImage>(this.apiUrl, { content }));
  }

}

export interface TestMessage {
  id: number;
  content: string;
}

// banner
export interface TestImage {
  id: number;
  content: string;
}