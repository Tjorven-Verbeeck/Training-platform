import { Injectable } from '@angular/core';
import { ComponentDTO } from './types';
import { BehaviorSubject } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class LanguageService {
  private showComponentsSubject = new BehaviorSubject<ComponentDTO[]>([]);
  showComponents$ = this.showComponentsSubject.asObservable();

  private fullComponentList: ComponentDTO[] = [];

  public languages = ['English', 'Dutch', 'French', 'German'];
  private currentLanguageSubject = new BehaviorSubject<string>('English');
  language$ = this.currentLanguageSubject.asObservable();
  
  constructor() { }

  setLanguage(language: string) {
    this.currentLanguageSubject.next(language);
    this.updateShowComponents();
  } 

  public get currentLanguage(): string {
  return this.currentLanguageSubject.value;
  }

  setFullComponentList(components: ComponentDTO[]) {
    this.fullComponentList = components;
    this.updateShowComponents();
  }

  updateShowComponents(components?: ComponentDTO[]): void {
    const source = components ?? this.fullComponentList;

    if (!Array.isArray(source)) {
      this.showComponentsSubject.next([]);
      return;
    }
  
    const updated = source.map(component => ({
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
