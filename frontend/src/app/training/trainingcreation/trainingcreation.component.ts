import { Component } from '@angular/core';
import { TrainingService } from '../training.service';
import { NgClass } from '@angular/common';

@Component({
  selector: 'app-trainingcreation',
  standalone: true,
  imports: [NgClass],
  templateUrl: './trainingcreation.component.html',
  styleUrl: './trainingcreation.component.css'
})
export class TrainingcreationComponent {
  steps: string[] = ["Basic Setup", "Modules", "Exam", "Preview"]
  currentStep: number = 1
  title: string = ""
  description: string = ""

  constructor(private service: TrainingService){}

  setStep(step: number){
    this.currentStep = step
  }

  saveTraining(){}
}
