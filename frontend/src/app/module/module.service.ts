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
  private currentModule: ModuleDTO = {
    id: 0,
    name: '',
    description: '',
    active: false,
    nameEnglish: '', descriptionEnglish: '',
    nameGerman: '', descriptionGerman: '',
    nameFrench: '', descriptionFrench: '',
    nameDutch: '', descriptionDutch: '',
    trainingID: 0,
    components: [],
    questions: [],
    time: "",
    progressPercentage: 0
  };

  constructor(private http: HttpClient) { }

  languageChanged = new BehaviorSubject<string>(localStorage.getItem('selectedLang') || 'en');
  
  private getHeaders(): HttpHeaders {
      const lang = localStorage.getItem('selectedLang') || 'en';
      return new HttpHeaders({ 'Accept-Language': lang });
  }

  getCurrentModule(): ModuleDTO {
    return this.currentModule;
  }

  setCurrentModule(module: ModuleDTO): void {
    this.currentModule = module;
  }

  setModuleDetails(
    nameEn: string, descEn: string,
    nameDe: string, descDe: string,
    nameFr: string, descFr: string,
    nameNl: string, descNl: string,
    active: boolean
  ) {
    const mod = this.getCurrentModule()!;
    Object.assign(mod, {
      nameEnglish: nameEn, descriptionEnglish: descEn,
      nameGerman:  nameDe, descriptionGerman:  descDe,
      nameFrench:  nameFr, descriptionFrench:  descFr,
      nameDutch:   nameNl, descriptionDutch:   descNl,
      active
    });
  }

  async createModule(module: FormData): Promise<ModuleDTO> {
    try {
      console.log('Creating module from form data');
      const created = await lastValueFrom(this.http.post<ModuleDTO>(this.apiUrl, module));
      this.resetModule();
      return created;
    } catch (error: any) {
      console.error("Error creating module:", error);
      if (error.status === 400 && error.error) {
        console.warn("Backend returned 400 but with a valid response:", error.error);
        return error.error;
      }
      throw new Error("Failed to create module");
    }
  }

  async updateModule(module: FormData): Promise<ModuleDTO> {
    try {
      const updated = await lastValueFrom(this.http.put<ModuleDTO>(this.apiUrl, module))
      this.resetModule()
      return updated
    } catch (error) {
      console.error("Error updating module:", error)
      throw new Error("Failed to update module")
    }
  }

  addModule(module: ModuleDTO): void {
    this.modules.push({...module});
    console.log('Added module:')
    console.log('Current modules:', this.modules)
    this.resetModule();
  }

  getModuleName(language: 'English' | 'German' | 'French' | 'Dutch'): string {
    const field = `name${language}` as keyof ModuleDTO;
    return this.currentModule[field] || '';
  }

  getModuleDescription(language: 'English' | 'German' | 'French' | 'Dutch'): string {
    const field = `description${language}` as keyof ModuleDTO;
    return this.currentModule[field] || '';
  }

  isModuleActive(): boolean {
    return this.currentModule.active;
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

  resetModule(): void {
    Object.assign(this.currentModule, {
      id: 0,
      name: '',
      description: '',
      active: false,
      nameEnglish: '', descriptionEnglish: '',
      nameGerman: '', descriptionGerman: '',
      nameFrench: '', descriptionFrench: '',
      nameDutch: '', descriptionDutch: '',
      trainingID: 0,
      components: [],
      questions: []
    });
  }

}