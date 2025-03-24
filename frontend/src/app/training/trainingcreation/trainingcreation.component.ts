import { Component } from '@angular/core';
import { TrainingService } from '../training.service';
import { ModuleService } from '../../module/module.service';
import { NgClass } from '@angular/common';
import { ModuleDTO, Training } from '../../types';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { ComponentService } from '../../component/component.service';
import { SharedModule } from '../../../shared/shared.module';
import { SaveServiceService } from '../../save-service.service';
import { AuthService } from '../../auth/auth.service';

@Component({
  selector: 'app-trainingcreation',
  standalone: true,
  imports: [NgClass, SharedModule, RouterModule],
  templateUrl: './trainingcreation.component.html',
  styleUrl: './trainingcreation.component.css'
})

export class TrainingcreationComponent {
  steps: string[] = ["BASIC_SETUP", "MODULES", "EXAM", "PREVIEW"]
  messages: string[] = ["TITLE_DESC_REQUIRED", "TRAINING_CREATE_SUCCESS", "TRAINING_CREATE_FAILURE"]
  currentStep: number = 1
  training : Training = {} as Training
  saveMessage?: string
  isSuccess?: boolean
  loading: boolean = false;
  selectedFile?: File;

  trainingModules: ModuleDTO[] = [];

  userData: any = [];

  constructor(private trainingService: TrainingService, private moduleService: ModuleService, private componentService: ComponentService, private saveService: SaveServiceService, private authService: AuthService){}

  async ngOnInit() {
    this.componentService.moduleCounter++;
    console.log(this.componentService.moduleCounter)
    this.trainingModules = this.moduleService.getModules();
    console.log('Modules to attach:', this.trainingModules);
    this.training.name = this.saveService.getTrainingName();
    this.training.description =this.saveService.getTrainingDescription();
    this.selectedFile = this.saveService.getTrainingImage();
    this.training.active = this.saveService.getTrainingActive();
    try {
      this.userData = await this.authService.getUserData();
    } catch (error) {
      console.error('Error fetching user data:', error);
      this.userData = null;
    }
  }

  setStep(step: number){
    this.currentStep = step
    this.saveService.setTrainingDetails(this.training.name,this.training.description, this.training.active, this.selectedFile)
  }

  onFileSelected(event: any): void {
    this.selectedFile = event.target.files[0];
  }

  toggleActive(event: any): void {
    this.training.active = event.target.checked;
  }

  saveTraining(){
    if (!this.training.name || !this.training.description) {
      this.isSuccess = false;
      this.saveMessage = this.messages[0];
      setTimeout(() => (this.saveMessage = undefined), 3000);
      return;
    }

    this.loading = true
    this.saveMessage = undefined

    this.training.modules = this.trainingModules;

    const formData = new FormData();
    formData.append('training', new Blob([JSON.stringify(this.training)], {type: 'application/json'}))
    if (this.selectedFile) {
      formData.append('imageFile', this.selectedFile)
    }

    this.trainingService.saveTraining(formData)
      .then(() =>{
        this.training = {} as Training
        this.selectedFile = undefined;
        this.isSuccess = true
        this.saveMessage = this.messages[1]
      })
      .catch(()=> {
        this.isSuccess = false
        this.saveMessage = this.messages[2]
      })
      .finally(()=>{
        this.loading = false;
        setTimeout(()=> this.saveMessage = undefined, 3000)
        this.moduleService.clearModules();
      })
  }
}
