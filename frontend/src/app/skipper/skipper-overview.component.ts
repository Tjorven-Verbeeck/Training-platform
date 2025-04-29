import { Component, OnInit } from '@angular/core';
import { SkipperService } from './skipper.service';
import { SkipperDTO, Training } from '../types';
import { ConfirmdialogComponent } from '../confirmdialog/confirmdialog.component';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { SharedModule } from '../../shared/shared.module';
import { CommonModule } from '@angular/common';
import { AuthService } from '../auth/auth.service';
import { TrainingService } from '../training/training.service';


@Component({
  selector: 'app-skipper-overview',
  standalone: true,
  imports: [ConfirmdialogComponent, RouterLink, RouterLinkActive, SharedModule],
  templateUrl: './skipper-overview.component.html',
  styleUrl: './skipper-overview.component.css',
})
export class SkipperComponent implements OnInit {
  
  skippers: SkipperDTO[] = [];
  training: Training[] | undefined = []; 
  showAssignModal = false;
  selectedSkipper: any = null;
  selectedTrainingId: string | null = null;
  dueDate: string | null = null;
  
  constructor(private skipperService: SkipperService, private authService: AuthService, private trainingService: TrainingService) {}
  
  async ngOnInit() {
    this.fetchSkippers();
  }

  fetchActiveTraining(): void{
    this.trainingService.getActiveTrainingForUser().subscribe(
      p =>{
        this.training = p
      }
    )
  }
  
  fetchSkippers(): void {
    this.skipperService.getAllSkipper().subscribe(
      (data) => {
        this.skippers = data;
        this.skippers.forEach(s => {
          console.log(s.id);
        });
      },
      (error) => {
        console.error('Error fetching skippers:', error);
      }
    );
  }

  openAssignTrainingModal(skipper: any) {
    this.selectedSkipper = skipper;
    this.selectedTrainingId = null;
    this.dueDate = null;
    this.showAssignModal = true;
    this.fetchActiveTraining();
  }

  closeAssignTrainingModal() {
    this.showAssignModal = false;
  }


  assignTraining() {
    if (!this.selectedTrainingId) return;

    const payload = {
      skipperId: this.selectedSkipper.id,
      trainingId: this.selectedTrainingId,
      dueDate: this.dueDate
    };


    console.log('Assigning training:', payload);

    this.closeAssignTrainingModal();
  }

  
}
