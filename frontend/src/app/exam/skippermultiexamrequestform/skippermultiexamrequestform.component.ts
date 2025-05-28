import { Component, OnInit, ViewChild } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../../auth/auth.service';
import { ExamService } from '../exam.service';
import { TrainingService } from '../../training/training.service';
import { SkipperService } from '../../skipper/skipper.service';
import { SharedModule } from '../../../shared/shared.module';
import { CommonModule } from '@angular/common';
import { FormsModule, NgForm } from '@angular/forms';
import { ExamRequest, Training } from '../../types';

@Component({
  selector: 'app-skipper-multi-exam-request-form',
  standalone: true,
  imports: [FormsModule, SharedModule, CommonModule, RouterLink],
  templateUrl: './skippermultiexamrequestform.component.html',
  styleUrl: './skippermultiexamrequestform.component.css'
})
export class SkipperMultiExamRequestFormComponent implements OnInit {
  @ViewChild('examForm') examForm!: NgForm;
  formData: ExamRequest = {
    skipperId: '',
    trainingId: 0,
    firstName: '',
    lastName: '',
    company: '',
    vatNumber: '',
    email: '',
    address: ''
  };
  userData: any;
  userId: string = '';
  trainingIds: number[] = [];
  trainingNames: string[] = [];
  selectedTrainings: Training[] = [];
  totalExamPrice: number = 0;
  skipperName: string = '';
  loading: boolean = false;
  saveMessage?: string;
  isSuccess?: boolean;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private authService: AuthService,
    private examService: ExamService,
    private trainingService: TrainingService,
    private skipperService: SkipperService
  ) {}

  async ngOnInit() {
    try {
      this.userData = await this.authService.getUserData();
      this.route.queryParams.subscribe(params => {
        this.userId = params['userId'];
        this.formData.skipperId = this.userId;
        this.trainingIds = params['trainingIds']?.split(',').map((id: string) => +id) || [];
        this.loadTrainingDetails();
        this.loadSkipperName();
      });
    } catch (error) {
      console.error('Error fetching user data:', error);
      this.isSuccess = false;
      this.saveMessage = 'FAILED_TO_LOAD_USER_DATA';
      setTimeout(() => this.saveMessage = undefined, 3000);
    }
  }

  loadSkipperName() {
    this.skipperService.getAllSkipper().subscribe(skippers => {
      const skipper = skippers.find(sk => sk.userId === this.userId);
      this.skipperName = skipper ? `${skipper.firstname} ${skipper.lastname}` : 'Unknown';
    });
  }

  loadTrainingDetails() {
    this.trainingService.getActiveTrainingForUser().subscribe(trainings => {
      this.selectedTrainings = trainings.filter(t => this.trainingIds.includes(t.id));
      this.trainingNames = this.selectedTrainings.map(t => t.name);
      this.totalExamPrice = this.selectedTrainings.reduce((sum, t) => sum + (t.examPrice || 0), 0);
    });
  }

  onSubmit() {
    this.loading = true;
    this.saveMessage = undefined;
    this.examService.requestMultiExams({ ...this.formData, trainingIds: this.trainingIds }).subscribe({
      next: () => {
        this.isSuccess = true;
        this.saveMessage = 'EXAM_REQUESTS_SUCCESS';
        setTimeout(() => {
          this.saveMessage = undefined;
          this.router.navigate(['/' + this.userData.role?.toLowerCase() + '/skipper-overview']);
        }, 3000);
      },
      error: (error) => {
        this.isSuccess = false;
        this.saveMessage = 'EXAM_REQUESTS_FAILURE';
        console.error('Error:', error);
        let message = 'EXAM_REQUESTS_FAILURE';
        if (error.status === 500 && error.error?.message?.includes('Failed to send email')) {
          message = 'EMAIL_NOTIFICATION_FAILED';
        } else if (error.status === 403) {
          message = 'UNAUTHORIZED_REQUEST';
        } else if (error.status === 404) {
          message = 'SKIPPER_NOT_FOUND';
        } else if (error.status === 400) {
          message = 'INVALID_REQUEST_DATA';
        }
        this.saveMessage = message;
        setTimeout(() => this.saveMessage = undefined, 3000);
      },
      complete: () => {
        this.loading = false;
      }
    });
  }
}