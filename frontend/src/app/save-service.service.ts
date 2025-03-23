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


  private moduleName: string = "";
  private moduleDescription: string = "";
  private trainingImage?: File;
  
  setTrainingDetails(
    nameEnglish: string, descriptionEnglish: string,
    nameGerman: string, descriptionGerman: string,
    nameFrench: string, descriptionFrench: string,
    nameDutch: string, descriptionDutch: string,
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

  getTrainingImage(): File | undefined {
    return this.trainingImage
  }

  
  setModuleDetails(name: string, description: string) {
    this.moduleName = name;
    this.moduleDescription = description;
  }

  getModuleName(): string {
    return this.moduleName;
  }

  getModuleDescription(): string {
    return this.moduleDescription;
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
    

    this.moduleName = '';
    this.moduleDescription = '';
    this.trainingImage = undefined;
  }
}
