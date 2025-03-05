import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Module } from '../types';
import { environment } from '../../environments/environment';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class ModuleService {

private apiUrl = `${environment.apiUrl}/module`;

  constructor(private http: HttpClient) { }
    getModules(id: number| undefined): Observable<Module[]>{
      return this.http.get<Module[]>(this.apiUrl +"/"+id)
    }
}
