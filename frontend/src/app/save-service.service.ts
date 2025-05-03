import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class SaveServiceService {

  constructor() { }

  private trainingNameEnglish: string = "";
  private trainingDescriptionEnglish: string = "";
  private trainingNameGerman: string = "";
  private trainingDescriptionGerman: string = "";
  private trainingNameFrench: string = "";
  private trainingDescriptionFrench: string = "";
  private trainingNameDutch: string = "";
  private trainingDescriptionDutch: string = "";
  private trainingActive: boolean = false;
  private trainingImage?: File;
  private product: string= "";

  private moduleNameEnglish: string = "";
  private moduleDescriptionEnglish: string = "";
  private moduleNameGerman: string = "";
  private moduleDescriptionGerman: string = "";
  private moduleNameFrench: string = "";
  private moduleDescriptionFrench: string = "";
  private moduleNameDutch: string = "";
  private moduleDescriptionDutch: string = "";
  private moduleActive: boolean = false ;
  
  
  setTrainingDetails(
    nameEnglish: string, descriptionEnglish: string,
    nameGerman: string, descriptionGerman: string,
    nameFrench: string, descriptionFrench: string,
    nameDutch: string, descriptionDutch: string,
    trainingActive: boolean,product: string,
    image?: File
  ) {
    this.trainingNameEnglish = nameEnglish;
    this.trainingDescriptionEnglish = descriptionEnglish;
    this.trainingNameGerman = nameGerman;
    this.trainingDescriptionGerman = descriptionGerman;
    this.trainingNameFrench = nameFrench;
    this.trainingDescriptionFrench = descriptionFrench;
    this.trainingNameDutch = nameDutch;
    this.trainingDescriptionDutch = descriptionDutch;

    this.trainingImage = image;
    this.trainingActive = trainingActive;
    this.product = product
  }

  
  getTrainingName(language: 'English' | 'German' | 'French' | 'Dutch'): string {
    switch (language) {
      case 'English':
        return this.trainingNameEnglish;
      case 'German':
        return this.trainingNameGerman;
      case 'French':
        return this.trainingNameFrench;
      case 'Dutch':
        return this.trainingNameDutch;
      default:
        return '';
    }
  }

  getTrainingDescription(language: 'English' | 'German' | 'French' | 'Dutch'): string {
    switch (language) {
      case 'English':
        return this.trainingDescriptionEnglish;
      case 'German':
        return this.trainingDescriptionGerman;
      case 'French':
        return this.trainingDescriptionFrench;
      case 'Dutch':
        return this.trainingDescriptionDutch;
      default:
        return '';
    }
  }

  getTrainingActive(): boolean {
    return this.trainingActive;
  }

  getTrainingImage(): File | undefined {
    return this.trainingImage
  }

  resetAll() {
    this.trainingNameEnglish = '';
    this.trainingDescriptionEnglish = '';
    this.trainingNameGerman = '';
    this.trainingDescriptionGerman = '';
    this.trainingNameFrench = '';
    this.trainingDescriptionFrench = '';
    this.trainingNameDutch = '';
    this.trainingDescriptionDutch = '';
    this.trainingActive = false
    this.product = ""
    

    this.moduleNameEnglish = '';
    this.moduleDescriptionEnglish = '';
    this.moduleNameGerman = '';
    this.moduleDescriptionGerman = '';
    this.moduleNameFrench = '';
    this.moduleDescriptionFrench = '';
    this.moduleNameDutch = '';
    this.moduleDescriptionDutch = '';
    this.moduleActive = false;
    this.trainingImage = undefined;
  }

  getProduct(): string{
    return this.product
  }
 
}
