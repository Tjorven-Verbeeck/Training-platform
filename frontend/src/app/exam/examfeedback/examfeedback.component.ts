import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { TrainingService } from '../../training/training.service';
import { SharedModule } from '../../../shared/shared.module';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-examfeedback',
  templateUrl: './examfeedback.component.html',
  imports: [SharedModule, CommonModule],
  standalone: true
})

export class ExamFeedbackComponent {
  exam: any;
  submission: any;
  examresult: any;
  training: any;

  constructor(private router: Router, private trainingService: TrainingService) {
    const nav = this.router.getCurrentNavigation();
    const state = nav?.extras.state as {
      exam: any;
      submission: any;
      examresult: any;
      training: any;
    };

    this.exam = state?.exam;
    this.submission = state?.submission;
    this.examresult = state?.examresult;
    this.training = state?.training;
  }
}
