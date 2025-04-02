import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { environment } from '../../environments/environment';
import { ModuleDTO } from '../types';
import { BehaviorSubject, lastValueFrom, switchMap } from 'rxjs';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class ModuleService {
  private apiUrl = `${environment.apiUrl}/module`;
  private modules: ModuleDTO[] = [];
  private currentModule: ModuleDTO | null = null;

  constructor(private http: HttpClient) { }

  languageChanged = new BehaviorSubject<string>(localStorage.getItem('selectedLang') || 'en');
    private getHeaders(): HttpHeaders {
      const lang = localStorage.getItem('selectedLang') || 'en';
      return new HttpHeaders({ 'Accept-Language': lang });
    }

  async createModule(module: ModuleDTO): Promise<ModuleDTO> {
    try {
      console.log('Creating module:', module);
      const createdModule = await lastValueFrom(this.http.post<ModuleDTO>(this.apiUrl, module));
      this.clearCurrentModule();
      return createdModule;
    } catch (error: any) {
      console.error("Error creating module:", error);
      if (error.status === 400 && error.error) {
        console.warn("Backend returned 400 but with a valid response:", error.error);
        return error.error;
      }
      throw new Error("Failed to create module");
    }
  }

  async updateModule(module: ModuleDTO): Promise<ModuleDTO> {
    try {
      return await lastValueFrom(this.http.put<ModuleDTO>(this.apiUrl, module)
      );
    } catch (error) {
      console.error("Error updating module:", error)
      throw new Error("Failed to update module")
    }
  }

  addModule(module: ModuleDTO) {
    this.modules.push(module);
    this.clearCurrentModule();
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
  getActiveTrainingModules(id: number|undefined): Observable<ModuleDTO[]>{
    return this.languageChanged.pipe(
          switchMap((lang) => this.http.get<ModuleDTO[]>(`${this.apiUrl}/active/` + id, { headers: this.getHeaders() }))
        );
  }

  getSpecificModule(id: number | undefined): Observable<ModuleDTO> {
    return this.http.get<ModuleDTO>(this.apiUrl + "/" + id)
  }

  setCurrentModule(module: ModuleDTO): void {
    this.currentModule = module;
  }

  getCurrentModule(): ModuleDTO | null {
    return this.currentModule;
  }

  clearCurrentModule(): void {
    this.currentModule = null;
  }

}



