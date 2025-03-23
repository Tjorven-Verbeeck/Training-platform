import { Component, OnInit } from '@angular/core';
import { TrainingService } from '../training.service';
import { Training } from '../../types';
import { RouterLink, RouterLinkActive, RouterModule } from '@angular/router';
import { CommonModule } from '@angular/common';
import { SharedModule } from '../../../shared/shared.module';

@Component({
  selector: 'app-usertrainingoverview',
  templateUrl: './usertrainingoverview.component.html',
  styleUrls: ['./usertrainingoverview.component.css'],
  standalone: true,
  imports: [RouterModule, CommonModule, SharedModule, RouterLink, RouterLinkActive],
})
export class UserTrainingOverviewComponent implements OnInit {
  training: Training[] = [];

  constructor(private trainingService: TrainingService) {}

  ngOnInit(): void {
    // Fetch only active trainings for the user change
    this.trainingService.getActiveTrainingForUser("en").subscribe((trainings) => {
      this.training = trainings;
    });
  }
}

