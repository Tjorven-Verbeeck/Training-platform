import { Injectable } from '@angular/core';
import { environment } from '../../environments/environment';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { ComponentDTO } from '../types';
import { lastValueFrom, Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class ComponentService {
  private apiUrl = `${environment.apiUrl}/component`;
  private components: ComponentDTO[] = [];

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
    this.components.push(component);
    // console.log(component.imagePath)
    console.log('Added component:', component);
  }

  getComponents(): ComponentDTO[] {
    return this.components;
  }

  clearComponents() {
    this.components = [];
  }
}
