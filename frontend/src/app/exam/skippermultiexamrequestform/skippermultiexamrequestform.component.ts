import { Component, OnInit, ViewChild } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { SharedModule } from '../../../shared/shared.module';
import { CommonModule } from '@angular/common';
import { ExamRequest, Training } from '../../types';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../../auth/auth.service';
import { ExamService } from '../exam.service';
import { TrainingService } from '../../training/training.service';
import { SkipperService } from '../../skipper/skipper.service';
import { ConfirmPopupComponent } from '../confirm-popup';

@Component({
  selector: 'app-skipper-multi-exam-request-form',
  standalone: true,
  imports: [FormsModule, SharedModule, CommonModule, RouterLink, ConfirmPopupComponent],
  templateUrl: './skippermultiexamrequestform.component.html',
  styleUrls: ['./skippermultiexamrequestform.component.css']
})
export class SkipperMultiExamRequestFormComponent implements OnInit {
  @ViewChild('examForm') examForm!: NgForm;
  formData: ExamRequest = {
    firstName: '',
    lastName: '',
    company: '',
    vatNumber: '',
    email: '',
    address: '',
    skipperId: '',
    trainingIds: []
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
  showConfirmPopup: boolean = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private authService: AuthService,
    private examService: ExamService,
    private trainingService: TrainingService,
    private skipperService: SkipperService
  ) { }

  async ngOnInit() {
    try {
      this.userData = await this.authService.getUserData();
      this.route.queryParams.subscribe(params => {
        this.userId = params['userId'];
        this.formData.skipperId = this.userId || '';
        this.trainingIds = params['trainingIds']?.split(',').map((id: string) => +id) || [];
        this.formData.trainingIds = this.trainingIds;
        console.debug('SkipperMultiExamRequestFormComponent: skipperId=', this.formData.skipperId, 'trainingIds=', this.formData.trainingIds);

        if (!this.formData.skipperId) {
          this.isSuccess = false;
          this.saveMessage = 'SKIPPER_NOT_FOUND';
          setTimeout(() => this.saveMessage = undefined, 3000);
          return;
        }

        this.loadTrainingDetails();
        this.loadSkipperName();
      });
    } catch (error) {
      console.error('Error fetching user data:', error);
      this.isSuccess = false;
      this.saveMessage = 'USER_DATA_FAILED';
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

  onFormSubmit() {
    if (this.examForm.valid && this.formData.skipperId && this.trainingIds.length > 0) {
      this.showConfirmPopup = true;
    } else {
      this.isSuccess = false;
      this.saveMessage = !this.formData.skipperId ? 'SKIPPER_NOT_FOUND' : 'NO_TRAININGS';
      setTimeout(() => this.saveMessage = undefined, 3000);
    }
  }

  handleConfirm(confirmed: boolean) {
    this.showConfirmPopup = false;
    if (confirmed) {
      this.submitExamRequest();
    }
  }

  private submitExamRequest() {
    this.loading = true;
    this.saveMessage = undefined;
    const payload: ExamRequest = {
      ...this.formData,
      skipperId: this.formData.skipperId,
      trainingIds: this.trainingIds
    };
    console.debug('Submitting payload:', payload);
    this.examService.requestMultiExams(payload).subscribe({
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
        console.error('Error:', error);
        let message = 'EXAM_REQUESTS_FAILED';
        if (error.status === 500 && error.error?.message?.includes('Failed to send email')) {
          message = 'EMAIL_FAILED';
        } else if (error.status === 403) {
          message = 'UNAUTHORIZED';
        } else if (error.status === 404 && error.error?.message?.includes('Training')) {
          message = 'TRAINING_NOT_FOUND';
        } else if (error.status === 404 && error.error?.message?.includes('Skipper')) {
          message = 'SKIPPER_NOT_FOUND';
        } else if (error.status === 400) {
          message = 'INVALID_DATA';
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