import { Injectable } from '@angular/core';
import { environment } from '../../environments/environment';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { ComponentDTO } from '../types';
import { lastValueFrom, Observable } from 'rxjs';
import { ModuleService } from '../module/module.service';

@Injectable({
  providedIn: 'root'
})
export class ComponentService {
  private apiUrl = `${environment.apiUrl}/component`;
  private moduleComponentLists: ComponentDTO[][] = [];
  public moduleCounter: number = -1;

  constructor(private http: HttpClient) { }

  async saveComponent(formData: FormData): Promise<ComponentDTO> {
      try {
        return await lastValueFrom(this.http.post<ComponentDTO>(this.apiUrl, formData));
      } catch (error) {
        console.error("Error saving component:", error)
        throw new Error("Failed to save component")
      }
    }

  addComponent(component: ComponentDTO) {
    if (this.moduleComponentLists[this.moduleCounter] == null){
      this.moduleComponentLists.push([])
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
   return this.http.get<ComponentDTO[]>(this.apiUrl+"/" + id)
  }
}
