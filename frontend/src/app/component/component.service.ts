import { Component, Injectable } from '@angular/core';
import { environment } from '../../environments/environment';
import { HttpClient, HttpHeaders} from '@angular/common/http';
import { ComponentDTO } from '../types';
import { lastValueFrom, Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})

export class ComponentService {
  private apiUrl = `${environment.apiUrl}/component`;
  private moduleComponentLists: ComponentDTO[][] = [];
  public moduleCounter: number = -1;

  constructor(private http: HttpClient) { }

  async saveComponentMedia(formData: FormData): Promise<{ imagePath?: string, videoPath?: string}> {
      try {
        return await lastValueFrom(this.http.post<{ imagePath?: string; videoPath?: string }>(this.apiUrl, formData));
      } catch (error) {
        console.error("Error saving media:", error)
        throw new Error("Failed to save media")
      }
  }

  async updateComponent(formData: FormData): Promise<ComponentDTO> {
      try {
        return await lastValueFrom(this.http.put<ComponentDTO>(this.apiUrl, formData, {
        })
        );
      } catch (error) {
        console.error("Error updating module:", error)
        throw new Error("Failed to update module")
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
   return this.http.get<ComponentDTO[]>(this.apiUrl+"/all/" + id)
  }

  async getSpecificComponent(id: number | undefined): Promise<ComponentDTO> {
    return await lastValueFrom(this.http.get<ComponentDTO>(this.apiUrl + "/" + id))
  }
}
