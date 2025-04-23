import { Component, Injectable } from '@angular/core';
import { environment } from '../environments/environment';
import { HttpClient } from '@angular/common/http';
import { Progress } from './types';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class ProgressService {
  private apiUrl = `${environment.apiUrl}/progress`;

  constructor(private http: HttpClient) { }

  update(componentId: number, completed: boolean): Observable<Progress>{
    return this.http.post<Progress>(this.apiUrl + "/update",{componentId,completed} )
  }

  getUserProgressForComponent(componentId:number):Observable<Progress>{
    return this.http.get<Progress>(this.apiUrl+"/"+componentId)
  }
}
