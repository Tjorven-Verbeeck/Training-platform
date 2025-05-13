import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { TrainingService } from '../../training/training.service';

@Component({
  selector: 'app-examfeedback',
  templateUrl: './examfeedback.component.html',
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
