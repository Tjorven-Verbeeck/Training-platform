import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class SaveServiceService {

  constructor() { }
  private trainingName: string = "";
  private trainingDescription: string ="";
  private trainingActive: boolean = false;
  private trainingImage?: File; 
  private moduleName: string = "";
  private moduleDescription: string =""
  private moduleActive: boolean = false;
  setTrainingDetails(name: string, description: string, active: boolean, image?: File) {
    this.trainingName = name;
    this.trainingDescription = description;
    this.trainingActive = active;
    this.trainingImage = image;
  }

  getTrainingName(): string {
    return this.trainingName;
  }

  getTrainingDescription(): string {
    return this.trainingDescription;
  }

  getTrainingActive(): boolean {
    return this.trainingActive;
  }

  getTrainingImage(): File | undefined {
    return this.trainingImage;
  }

  setModuleDetails(name: string, description: string, active: boolean){
    this.moduleName = name
    this.moduleDescription = description
    this.moduleActive = active
  }
  getModuleName():string{
    return this.moduleName;
  }
  getModuleDescription():string{
    return this.moduleDescription;
  }
  getModuleActive(): boolean{
    return this.moduleActive;
  }
  resetAll(){
    this.trainingName = "";
    this.trainingDescription = "";
    this.trainingActive = false;
    this.trainingImage = undefined;
    this.moduleName = "";
    this.moduleDescription ="";
    this.moduleActive = false;
  }
}
