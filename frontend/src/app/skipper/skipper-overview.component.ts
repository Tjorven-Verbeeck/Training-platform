import { Component, OnInit } from '@angular/core';
import { SkipperService } from './skipper.service';
import { SkipperDTO, Training } from '../types';
import { RouterLink, RouterLinkActive } from '@angular/router';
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
  displayedSkippers: SkipperDTO[] = []; 
  trainings: Training[] | undefined;
  showTrainings: Training[] | undefined;
  userData: any = [];
  showTrainingsBool: boolean = true;
  currentPage: number = 0;
  pageSize: number = 10;
  totalPages: number = 0;
  totalElements: number = 0;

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
        this.totalElements = data.length;
        this.totalPages = Math.ceil(this.totalElements / this.pageSize);
        this.updateDisplayedSkippers();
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
      }
    ); 
  }

  toggleTrainings() {
    this.showTrainingsBool = !this.showTrainingsBool;
  }

  updateDisplayedSkippers(): void {
    const start = this.currentPage * this.pageSize;
    const end = start + this.pageSize;
    this.displayedSkippers = this.skippers.slice(start, end);
  }

  nextPage(): void {
    if (this.currentPage < this.totalPages - 1) {
      this.currentPage++;
      this.updateDisplayedSkippers();
    }
  }

  previousPage(): void {
    if (this.currentPage > 0) {
      this.currentPage--;
      this.updateDisplayedSkippers();
    }
  }
}