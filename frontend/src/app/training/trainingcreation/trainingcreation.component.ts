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

  constructor(private service: TrainingService){}

  setStep(step: number){
    this.currentStep = step
  }

  saveTraining(){
    this.service.saveTraining(this.training)
  }
}
