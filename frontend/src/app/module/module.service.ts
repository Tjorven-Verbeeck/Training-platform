import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { environment } from '../../environments/environment';
import { ModuleDTO } from '../types';
import { lastValueFrom } from 'rxjs';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class ModuleService {
  private apiUrl = `${environment.apiUrl}/module`;
  private modules: ModuleDTO[] = [];

  constructor(private http: HttpClient) { }

  async saveModule(module: ModuleDTO): Promise<ModuleDTO> {
    try {
      return await lastValueFrom(this.http.post<ModuleDTO>(this.apiUrl, module, {
        headers: new HttpHeaders({
          'Content-Type': 'application/json'
        })
      })
      );
    } catch (error) {
      console.error("Error saving module:", error)
      throw new Error("Failed to save module")
    }
  }

  async updateModule(module: ModuleDTO): Promise<ModuleDTO> {
    try {
      return await lastValueFrom(this.http.put<ModuleDTO>(this.apiUrl, module, {
        headers: new HttpHeaders({
          'Content-Type': 'application/json'
        })
      })
      );
    } catch (error) {
      console.error("Error updating module:", error)
      throw new Error("Failed to update module")
    }
  }

  addModule(module: ModuleDTO) {
    this.modules.push(module);
    console.log('Added module:', module);
  }

  getModules(): ModuleDTO[] {
    return this.modules;
  }

  clearModules() {
    this.modules = [];
  }

  getSpecificTrainingModules(id: number | undefined): Observable<ModuleDTO[]> {
    return this.http.get<ModuleDTO[]>(this.apiUrl + "/all/" + id)
  }

  getSpecificModule(id: number | undefined): Observable<ModuleDTO> {
    return this.http.get<ModuleDTO>(this.apiUrl + "/" + id)
  }

}



