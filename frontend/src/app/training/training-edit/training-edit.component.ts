import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { TrainingService } from '../training.service';
import { Training } from '../../types';
import { NgClass } from '@angular/common';
import { from } from 'rxjs';
import { SharedModule } from '../../../shared/shared.module';
import { ModulelistComponent } from "../../module/modulelist/modulelist.component";

@Component({
  selector: 'app-trainingedit',
  standalone: true,
  imports: [NgClass, SharedModule, ModulelistComponent],
  templateUrl: './training-edit.component.html',
  styleUrls: ['./training-edit.component.css']
})
export class TrainingEditComponent implements OnInit {
  steps: string[] = ["BASIC_SETUP", "MODULES", "EXAM", "PREVIEW"];
  currentStep: number = 1;
  training: Training = {} as Training;
  saveMessage?: string;
  isSuccess?: boolean;
  loading: boolean = false;
  selectedFile?: File;
  isEditing: boolean = true;

  constructor(private service: TrainingService, private route: ActivatedRoute, private router: Router) {}

  ngOnInit(): void {
    const trainingId = +this.route.snapshot.paramMap.get('id')!;
    
  from(this.service.getTrainingById(trainingId)).subscribe(
    (training: Training) => {
      this.training = training;
      console.log(this.training.id);
    },
    (error) => {
      console.error('Error fetching training data:', error);
      if (error?.status === 404) {
        console.error('Training not found');
        console.log(this.training.id);
      } else if (error?.status === 500) {
        console.error('Server error');
        console.log(this.training.id);
      } else {
        console.error('Unexpected error occurred');
        console.log(this.training.id);
      }
    }
  );
  }

  setStep(step: number) {
    this.currentStep = step;
  }

  onFileSelected(event: any): void {
    this.selectedFile = event.target.files[0];
  }

  toggleActive(event: any): void {
    this.training.active = event.target.checked;
  }

  saveTraining() {
    if (!this.training.name || !this.training.description) {
      this.isSuccess = false;
      this.saveMessage = "TITLE_DESC_REQUIRED";
      setTimeout(() => (this.saveMessage = undefined), 3000);
      return;
    }

    this.loading = true;
    this.saveMessage = undefined;

    const formData = new FormData();
    formData.append('training', new Blob([JSON.stringify(this.training)], { type: 'application/json' }));
    if (this.selectedFile) {
      formData.append('imageFile', this.selectedFile);
    }

    this.service.updateTraining(this.training.id, formData)
      .then(() => {
        this.isSuccess = true;
        this.saveMessage = "TRAINING_UPDATE_SUCCESS";
      })
      .catch(() => {
        this.isSuccess = false;
        this.saveMessage = "TRAINING_UPDATE_FAILURE";
      })
      .finally(() => {
        this.loading = false;
        setTimeout(() => this.saveMessage = undefined, 3000);
      });
  }
}
