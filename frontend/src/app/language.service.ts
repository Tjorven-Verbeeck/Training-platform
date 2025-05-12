import { Injectable } from '@angular/core';
import { ComponentDTO } from './types';
import { BehaviorSubject } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class LanguageService {
  private showComponentsSubject = new BehaviorSubject<ComponentDTO[]>([]);
  showComponents$ = this.showComponentsSubject.asObservable();

  public languages = ['English', 'Dutch', 'French', 'German'];
  public currentLanguage = 'English';
  
  constructor() { }

  setLanguage(language: string) {
    this.currentLanguage = language;
  }

  updateShowComponents(components: ComponentDTO[] = []): void {
    if (!Array.isArray(components)) {
      this.showComponentsSubject.next([]);
      return;
    }
  
    const updated = components.map(component => ({
      ...component,
      text: this.getTextByLanguage(component),
      base64Media: this.getMediaByLanguage(component),
      mediaType: component.mediaType,
    }));
  
    this.showComponentsSubject.next(updated);
  }
  

  getTextByLanguage(component: ComponentDTO): string {
    if ((component['textEnglish'] && !component[`text${this.currentLanguage}`]) || (component['textEnglish'] && component[`text${this.currentLanguage}`] == '')){
      return `No ${this.currentLanguage} text available`
    } else {
      return component[`text${this.currentLanguage}`]
    }
  }

  getMediaByLanguage(component: ComponentDTO): string | null {
    switch (this.currentLanguage) {
      case 'English': return component.base64MediaEnglish ?? null;
      case 'Dutch': return component.base64MediaDutch ?? null;  
      case 'German': return component.base64MediaGerman ?? null;
      case 'French': return component.base64MediaFrench ?? null;
      default: return null;
    }
  }
}
