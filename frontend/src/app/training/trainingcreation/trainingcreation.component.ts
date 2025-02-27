import { Component } from '@angular/core';
import { TrainingService } from '../training.service';
import { NgClass } from '@angular/common';
import { Training } from '../../types';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-trainingcreation',
  standalone: true,
  imports: [NgClass, FormsModule],
  templateUrl: './trainingcreation.component.html',
  styleUrl: './trainingcreation.component.css'
})

export class TrainingcreationComponent {
  steps: string[] = ["Basic Setup", "Modules", "Exam", "Preview"]
  currentStep: number = 1
  training : Training = {} as Training
  saveMessage?: string
  isSuccess?: boolean
  loading: boolean = false;
  selectedFile?: File;

  constructor(private service: TrainingService){}

  setStep(step: number){
    this.currentStep = step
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
      this.saveMessage = "Title and description are required.";
      setTimeout(() => (this.saveMessage = undefined), 3000);
      return;
    }

    this.loading = true
    this.saveMessage = undefined

    const formData = new FormData();
    formData.append('training', new Blob([JSON.stringify(this.training)], {type: 'application/json'}))
    if (this.selectedFile) {
      formData.append('imageFile', this.selectedFile)
    }

    this.service.saveTraining(formData)
      .then(()=>{
        this.training = {} as Training
        this.selectedFile = undefined;
        this.isSuccess = true
        this.saveMessage = "Training created successfully"
      })
      .catch(()=> {
        this.isSuccess = false
        this.saveMessage = "Failed to create Training"
      })
      .finally(()=>{
        this.loading = false;
        setTimeout(()=> this.saveMessage = undefined, 3000)
      })
  }
}
