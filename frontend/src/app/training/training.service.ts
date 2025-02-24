import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { training } from '../types';
import { environment } from '../../environments/environment.development';

@Injectable({
  providedIn: 'root'
})
export class TrainingService {
private apiUrl = `${environment.apiUrl}`

  constructor(private http: HttpClient) { }

  getAllTraining(): Observable<training[]>
  {
    return this.http.get<training[]>(this.apiUrl+"/training")
  }
  deleteTraining(id: number|undefined): Observable<void>{
   return this.http.delete<void>(this.apiUrl+"/training/"+id)
  }
}
