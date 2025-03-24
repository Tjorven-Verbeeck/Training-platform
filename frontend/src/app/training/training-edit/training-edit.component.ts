import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { TrainingService } from '../training.service';
import { Training } from '../../types';
import { NgClass } from '@angular/common';
import { SharedModule } from '../../../shared/shared.module';
import { ModulelistComponent } from "../../module/modulelist/modulelist.component";
import { AuthService } from '../../auth/auth.service';

@Component({
  selector: 'app-trainingedit',
  standalone: true,
  imports: [NgClass, SharedModule, ModulelistComponent, RouterLink],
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
  userData: any = [];

  constructor(private service: TrainingService, private route: ActivatedRoute, private router: Router, private authService: AuthService) { }

  async ngOnInit(): Promise<void> {
    const trainingId = +this.route.snapshot.paramMap.get('id')!;
    this.service.getTrainingById(trainingId)
      .then((training) => {
        this.training = training;
        console.log(this.training.id);
      })
      .catch((error) => {
        console.error('Error fetching training data:', error);
      });
    try {
      this.userData = await this.authService.getUserData();
    } catch (error) {
      console.error('Error fetching user data:', error);
      this.userData = null;
    }
  }

  setStep(step: number): void {
    this.currentStep = step;
  }

  onFileSelected(event: any): void {
    this.selectedFile = event.target.files[0];
  }

  toggleActive(event: any): void {
    this.training.active = event.target.checked;
  }

  saveTraining() {
    //change
    if (!this.training.nameEnglish || !this.training.descriptionEnglish) {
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
        this.router.navigate([`/${this.userData.role?.toLowerCase()}/training-overview`]);
      });
  }
}
