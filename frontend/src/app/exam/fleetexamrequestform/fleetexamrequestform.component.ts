import { Component, OnInit, ViewChild } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { SharedModule } from '../../../shared/shared.module';
import { CommonModule } from '@angular/common';
import { SkipperDTO, Training, ExamRequest } from '../../types';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../../auth/auth.service';
import { ExamService } from '../exam.service';
import { TrainingService } from '../../training/training.service';

@Component({
  selector: 'app-fleetexamrequestform',
  standalone: true,
  imports: [FormsModule, SharedModule, CommonModule, RouterLink],
  templateUrl: './fleetexamrequestform.component.html',
  styleUrls: ['./fleetexamrequestform.component.css']
})
export class FleetExamRequestFormComponent implements OnInit {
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
  selectedSkippers: SkipperDTO[] = [];
  trainingId: string = '';
  training: Training | undefined;
  totalExamPrice: number = 0;
  loading: boolean = false;
  saveMessage?: string;
  isSuccess?: boolean;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private authService: AuthService,
    private examService: ExamService,
    private trainingService: TrainingService
  ) {}

  async ngOnInit() {
    try {
      this.userData = await this.authService.getUserData();
      this.route.queryParams.subscribe(params => {
        this.trainingId = params['trainingId'] || '';
        this.formData.trainingId = this.trainingId ? +this.trainingId : 0;
        console.debug('FleetExamRequestFormComponent: trainingId from queryParams=', this.trainingId); // Debug

        // Get selectedSkippers from state
        const navigation = this.router.getCurrentNavigation();
        let state = navigation?.extras.state as { selectedSkippers: SkipperDTO[] };
        if (!state?.selectedSkippers) {
          state = history.state as { selectedSkippers: SkipperDTO[] };
        }
        this.selectedSkippers = state?.selectedSkippers || [];
        console.debug('FleetExamRequestFormComponent: selectedSkippers=', this.selectedSkippers); // Debug

        if (!this.trainingId) {
          this.isSuccess = false;
          this.saveMessage = 'TRAINING_ID_MISSING';
          setTimeout(() => this.saveMessage = undefined, 4000);
          return;
        }

        if (this.selectedSkippers.length === 0) {
          this.isSuccess = false;
          this.saveMessage = 'NO_SKIPPERS_SELECTED';
          setTimeout(() => this.saveMessage = undefined, 4000);
        }

        this.loadTrainingDetails();
      });
    } catch (error) {
      console.error('Error fetching user data:', error);
      this.isSuccess = false;
      this.saveMessage = 'FAILED_TO_LOAD_USER_DATA';
      setTimeout(() => this.saveMessage = undefined, 4000);
    }
  }

  loadTrainingDetails() {
    if (this.trainingId) {
      this.trainingService.getActiveTrainingById(+this.trainingId).subscribe({
        next: (training) => {
          this.training = training;
          this.totalExamPrice = this.selectedSkippers.length * (training.examPrice || 0);
          console.debug('FleetExamRequestFormComponent: training=', this.training); // Debug
        },
        error: (error) => {
          console.error('Error fetching training:', error);
          this.isSuccess = false;
          this.saveMessage = 'TRAINING_NOT_FOUND';
          setTimeout(() => this.saveMessage = undefined, 4000);
        }
      });
    }
  }

  getFormattedSkippers(): string {
    return this.selectedSkippers.length > 0
      ? this.selectedSkippers.map(s => `${s.firstname} ${s.lastname}`).join(', ')
      : 'No skippers selected';
  }

  onSubmit() {
    if (this.selectedSkippers.length === 0) {
      this.isSuccess = false;
      this.saveMessage = 'NO_SKIPPERS_SELECTED';
      setTimeout(() => this.saveMessage = undefined, 4000);
      return;
    }

    this.loading = true;
    this.saveMessage = undefined;
    const payload = {
      ...this.formData,
      skipperIds: this.selectedSkippers.map(s => s.userId)
    };
    console.debug('Submitting payload:', payload); // Debug
    this.examService.requestBulkSkipperExams(payload).subscribe({
      next: () => {
        this.isSuccess = true;
        this.saveMessage = 'EXAM_REQUESTS_SUCCESS';
        setTimeout(() => {
          this.saveMessage = undefined;
          this.router.navigate(['fleetmanager/training-overview']);
        }, 3000);
      },
      error: (error) => {
        this.isSuccess = false;
        console.error('Error submitting exam request:', error);
        let message = 'EXAM_REQUESTS_FAILURE';
        if (error.status === 500 && error.error?.message?.includes('Failed to send email')) {
          message = 'EMAIL_NOTIFICATION_FAILED';
        } else if (error.status === 403) {
          message = 'UNAUTHORIZED_REQUEST';
        } else if (error.status === 404 && error.error?.message?.includes('Training')) {
          message = 'TRAINING_NOT_FOUND';
        } else if (error.status === 404 && error.error?.message?.includes('Skipper')) {
          message = 'SKIPPER_NOT_FOUND';
        } else if (error.status === 400) {
          message = 'INVALID_REQUEST_DATA';
        }
        this.saveMessage = message;
        setTimeout(() => this.saveMessage = undefined, 4000);
      },
      complete: () => {
        this.loading = false;
      }
    });
  }
}