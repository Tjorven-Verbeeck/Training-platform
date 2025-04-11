import { Injectable } from '@angular/core';
import { environment } from '../../environments/environment';
import { HttpClient, HttpHeaders} from '@angular/common/http';
import { ComponentDTO } from '../types';
import { BehaviorSubject, lastValueFrom, Observable, switchMap } from 'rxjs';

@Injectable({
  providedIn: 'root'
})

export class ComponentService {
  private apiUrl = `${environment.apiUrl}/component`;
  private moduleComponentLists: ComponentDTO[][] = [];
  public moduleCounter: number = -1;

  constructor(private http: HttpClient) { }
  languageChanged = new BehaviorSubject<string>(localStorage.getItem('selectedLang') || 'en');
      private getHeaders(): HttpHeaders {
        const lang = localStorage.getItem('selectedLang') || 'en';
        return new HttpHeaders({ 'Accept-Language': lang });
      }

  async saveComponentMedia(formData: FormData): Promise<{ 
    imagePathEnglish?: string, videoPathEnglish?: string, 
    imagePathDutch?: string, videoPathDutch?: string, 
    imagePathGerman?: string, videoPathGerman?: string,
    imagePathFrench?: string, videoPathFrench?: string 
}> {
    try {
        
        const response = await lastValueFrom(this.http.post<{ 
            imagePathEnglish?: string, videoPathEnglish?: string, 
            imagePathDutch?: string, videoPathDutch?: string, 
            imagePathGerman?: string, videoPathGerman?: string,
            imagePathFrench?: string, videoPathFrench?: string 
        }>(this.apiUrl, formData));


        if (response) {
          console.log(response);
            return response; 
        } else {
            throw new Error("No media paths returned from backend");
        }
    } catch (error) {
        console.error("Error saving media:", error);
        throw new Error("Failed to save media");
    }
}

  async createComponent(formData: FormData): Promise<ComponentDTO> {
    try {
      console.log("Creating component with form data for module");
      return await lastValueFrom(this.http.post<ComponentDTO>(`${this.apiUrl}/create`, formData));
    } catch (error) {
      console.error("Error creating component:", error);
      throw new Error("Failed to create component");
    }
  }

  async updateComponent(formData: FormData): Promise<ComponentDTO> {
      try {
        return await lastValueFrom(this.http.put<ComponentDTO>(this.apiUrl, formData, {
        })
        );
      } catch (error) {
        console.error("Error updating component:", error)
        throw new Error("Failed to update component")
      }
  }

  addComponent(component: ComponentDTO) {
    if (!this.moduleComponentLists[this.moduleCounter]) {
      this.moduleComponentLists[this.moduleCounter] = [];
    }
    this.moduleComponentLists[this.moduleCounter].push(component);
    console.log('Added component:', component);
  }

  getComponents(): ComponentDTO[] {
    return this.moduleComponentLists[this.moduleCounter];
  }

  clearComponents() {
    this.moduleComponentLists = [];
  }

  getComponentsForSpecificModule(id: number): Observable<ComponentDTO[]>{
   return this.http.get<ComponentDTO[]>(this.apiUrl+"/all/" + id)
  }
  getActiveComponentsForSpecificModule(id: number): Observable<ComponentDTO[]>{
    return this.languageChanged.pipe(
      switchMap((lang) => this.http.get<ComponentDTO[]>(this.apiUrl+"/active/" + id, { headers: this.getHeaders() }))
    );
   }

  async getSpecificComponent(id: number | undefined): Promise<ComponentDTO> {
    return await lastValueFrom(this.http.get<ComponentDTO>(this.apiUrl + "/" + id))
  }

  getMediaByLanguage(component: ComponentDTO, language: string): string | null {
    switch (language) {
      case 'English': return component.base64MediaEnglish ?? null;
      case 'Dutch': return component.base64MediaDutch ?? null;  
      case 'German': return component.base64MediaGerman ?? null;
      case 'French': return component.base64MediaFrench ?? null;
      default: return null;
    }
  }
  
  getMediaType(component: ComponentDTO): string | null |undefined {
    return component.mediaType;
  }
}
