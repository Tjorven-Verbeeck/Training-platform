import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class SaveServiceService {

  constructor() { }
  private trainingName: string = "";
  private trainingDescription: string ="";
  private trainingImage?: File; 
  private moduleName: string = "";
  private moduleDescription: string =""
  setTrainingDetails(name: string, description: string, image?: File) {
    this.trainingName = name;
    this.trainingDescription = description;
    this.trainingImage = image;
  }

  getTrainingName(): string {
    return this.trainingName;
  }

  getTrainingDescription(): string {
    return this.trainingDescription;
  }

  getTrainingImage(): File | undefined {
    return this.trainingImage;
  }

  setModuleDetails(name: string, description: string){
    this.moduleName = name
    this.moduleDescription = description
  }
  getModuleName():string{
    return this.moduleName;
  }
  getModuleDescription():string{
    return this.moduleDescription;
  }
  resetAll(){
    this.trainingName = "";
    this.trainingDescription = "";
    this.trainingImage = undefined;
    this.moduleName = "";
    this.moduleDescription ="";
  }
}
