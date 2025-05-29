import { Component, OnInit } from '@angular/core';
import { SkipperService } from './skipper.service';
import { SkipperDTO, Training } from '../types';
import { RouterLink } from '@angular/router';
import { SharedModule } from '../../shared/shared.module';
import { AuthService } from '../auth/auth.service';
import { TrainingService } from '../training/training.service';

@Component({
  selector: 'app-skipper-overview',
  standalone: true,
  imports: [RouterLink, SharedModule],
  templateUrl: './skipper-overview.component.html',
  styleUrl: './skipper-overview.component.css',
})
export class SkipperComponent implements OnInit {
  skippers: SkipperDTO[] = [];
  trainings: Training[] | undefined;
  activeExamTrainings: Training[] = [];
  userData: any = [];

  constructor(
    private trainingService: TrainingService,
    private skipperService: SkipperService,
    private authService: AuthService
  ) {}

  async ngOnInit() {
    try {
      this.userData = await this.authService.getUserData();
      this.fetchTrainings();
      this.fetchSkippers();
    } catch (error) {
      console.error('Error fetching user data:', error);
      this.userData = null;
    }
  }

  fetchSkippers(): void {
    this.skipperService.getAllSkipper().subscribe(
      (data) => {
        this.skippers = data;
        console.log(this.skippers);
      },
      (error) => {
        console.error('Error fetching skippers:', error);
      }
    );
  }

  fetchTrainings(): void {
    this.trainingService.getActiveTrainingForUser().subscribe(
      (p) => {
        this.trainings = p;
        this.activeExamTrainings = this.trainings?.filter(
          (training) => training.examActive
        ) || [];
      },
      (error) => {
        console.error('Error fetching trainings:', error);
        this.activeExamTrainings = [];
      }
    );
  }
}