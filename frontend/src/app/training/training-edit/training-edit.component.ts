import { Component, OnInit, OnDestroy } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { TrainingService } from '../training.service';
import { ModuleDTO, Training } from '../../types';
import { NgClass } from '@angular/common';
import { SharedModule } from '../../../shared/shared.module';
import { ModulelistComponent } from "../../module/modulelist/modulelist.component";
import { AuthService } from '../../auth/auth.service';
import { Subscription } from 'rxjs';
import { TrainingcreationComponent } from '../trainingcreation/trainingcreation.component';
import { ModuleService } from '../../module/module.service';
import { ComponentService } from '../../component/component.service';
import { SaveServiceService } from '../../save-service.service';

@Component({
  selector: 'app-trainingedit',
  standalone: true,
  imports: [NgClass, SharedModule, ModulelistComponent, RouterLink],
  templateUrl: './training-edit.component.html',
  styleUrls: ['./training-edit.component.css']
})
export class TrainingEditComponent {
  languages = ['English', 'Dutch', 'French', 'German'];
  currentLanguage = 'English';
  steps: string[] = ["BASIC_SETUP", "MODULES", "EXAM", "PREVIEW"];
  messages: string[] = ["TITLE_DESC_REQUIRED", "TRAINING_CREATE_SUCCESS", "TRAINING_CREATE_FAILURE"];
  currentStep: number = 1;
  training: Training = {} as Training;
  saveMessage?: string;
  isSuccess?: boolean;
  loading: boolean = false;
  selectedFile?: File;
  trainingModules: ModuleDTO[] = [];

  constructor(
      private trainingService: TrainingService, 
      private moduleService: ModuleService, 
      private componentService: ComponentService, 
      private saveService: SaveServiceService
    ) {}

    setLanguage(language: string) {
      this.currentLanguage = language;
    }

    ngOnInit() {
      this.componentService.moduleCounter++;  
      console.log(this.componentService.moduleCounter);
      
      
      this.trainingModules = this.moduleService.getModules();
      console.log('Modules to attach:', this.trainingModules);
  
      
      this.training.nameEnglish = this.saveService.getTrainingName('English');
      this.training.descriptionEnglish = this.saveService.getTrainingDescription('English');
      this.training.nameGerman = this.saveService.getTrainingName('German');
      this.training.descriptionGerman = this.saveService.getTrainingDescription('German');
      this.training.nameFrench = this.saveService.getTrainingName('French');
      this.training.descriptionFrench = this.saveService.getTrainingDescription('French');
      this.training.nameDutch = this.saveService.getTrainingName('Dutch');
      this.training.descriptionDutch = this.saveService.getTrainingDescription('Dutch');
      
      
      this.selectedFile = this.saveService.getTrainingImage();
      this.training.active = this.saveService.getTrainingActive();
    }
  
    setStep(step: number) {
      this.currentStep = step;
  
      
      this.saveService.setTrainingDetails(
        this.training.nameEnglish, this.training.descriptionEnglish, 
        this.training.nameGerman, this.training.descriptionGerman, 
        this.training.nameFrench, this.training.descriptionFrench, 
        this.training.nameDutch, this.training.descriptionDutch,this.training.active, 
        this.selectedFile 
      );
    }
  
    
    onFileSelected(event: any): void {
      this.selectedFile = event.target.files[0];
    }
  
    
    toggleActive(event: any): void {
      this.training.active = event.target.checked;
    }
  
    
    removeModule(index: number) {
      this.trainingModules.splice(index, 1);
    }
  
    
    saveTraining() {
      
      if (!this.training.nameEnglish || !this.training.descriptionEnglish ) {
        this.isSuccess = false;
        this.saveMessage = this.messages[0];  
        setTimeout(() => (this.saveMessage = undefined), 3000);
        return;
      }
  
      this.loading = true;  
      this.saveMessage = undefined;  
      this.training.modules = this.trainingModules;  
  
      console.log(this.trainingModules)
  
      const formData = new FormData();
      formData.append('training', new Blob([JSON.stringify(this.training)], { type: 'application/json' }));
  
      
      if (this.selectedFile) {
        formData.append('imageFile', this.selectedFile);
      }
  
      
      this.trainingService.saveTraining(formData)
        .then(() => {
          this.training = {} as Training; 
          this.selectedFile = undefined;  
          this.isSuccess = true;  
          this.saveMessage = this.messages[1];  
        })
        .catch(() => {
          this.isSuccess = false;  
          this.saveMessage = this.messages[2];  
        })
        .finally(() => {
          this.loading = false;  
          setTimeout(() => this.saveMessage = undefined, 3000);  
          this.moduleService.clearModules();  
        });
    }
    isLanguageFilled(lang: string): boolean {
      const nameField = this.training[this.getLanguageField('name', lang)];
      const descriptionField = this.training[this.getLanguageField('description', lang)];
      return !!(nameField && descriptionField);  
    }
    
    getLanguageField(fieldName: string, language?: string): string {
      const langKey = (language || this.currentLanguage).toLowerCase();
      return `${fieldName}${langKey.charAt(0).toUpperCase() + langKey.slice(1)}`;
    }
    
    
  }
