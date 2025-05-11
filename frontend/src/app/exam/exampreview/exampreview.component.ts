import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { ExamDTO } from '../../types';
import { ExamService } from '../exam.service';
import { ActivatedRoute } from '@angular/router';
import { AuthService } from '../../auth/auth.service';

@Component({
  standalone: true,
  selector: 'app-exampreview',
  imports: [CommonModule],
  templateUrl: './exampreview.component.html',
})

export class ExampreviewComponent implements OnInit {
  exam: ExamDTO | null = null;
  loading: boolean = false;
  error: string | null = null;

  constructor(
    private route: ActivatedRoute,
    private examService: ExamService,
    private authService: AuthService
  ) {}

  async ngOnInit(): Promise<void> {
    const trainingId = this.route.snapshot.queryParamMap.get('trainingId');

    if (!trainingId) {
      this.error = 'Missing training id';
      return;
    }

    const userData = await this.authService.getUserData();
    const userId = userData?.userId;
    if (!userId) {
      this.error = 'Missing user id';
      return;
    }

    this.loading = true;

    this.examService.generateExam(Number(trainingId), userId).subscribe({
      next: (exam) => {
        this.exam = exam;
        this.loading = false;
        console.log(this.exam);
      },
      error: (err) => {
        this.error = 'Failed to load exam data: ' + err;
        this.loading = false;
      }
    });
  }
}
