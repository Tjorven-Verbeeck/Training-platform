import { Component, OnInit, ViewChild } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../../auth/auth.service';
import { ExamService } from '../exam.service';
import { SharedModule } from '../../../shared/shared.module';
import { CommonModule } from '@angular/common';
import { FormsModule, NgForm } from '@angular/forms';
import { ExamRequest } from '../../types';

@Component({
  selector: 'app-examrequestform',
  standalone: true,
  imports: [FormsModule, SharedModule, CommonModule, RouterLink],
  templateUrl: './examrequestform.component.html',
  styleUrls: ['./examrequestform.component.css']
})
export class ExamRequestFormComponent implements OnInit {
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
  trainingId!: number;
  examPrice: number = 0;
  loading: boolean = false;
  saveMessage?: string;
  isSuccess?: boolean;


  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private authService: AuthService,
    private examService: ExamService
  ) {}

  async ngOnInit() {
    try {
      this.userData = await this.authService.getUserData();
      this.formData.skipperId = this.userData.userId;
      this.route.queryParams.subscribe(params => {
        this.trainingId = +params['trainingId'];
        this.formData.trainingId = this.trainingId;
        this.examPrice = +params['examPrice'];
      });
    } catch (error) {
      console.error('Error fetching user data:', error);
      this.isSuccess = false;
      this.saveMessage = 'FAILED_TO_LOAD_USER_DATA';
      setTimeout(() => this.saveMessage = undefined, 3000);
    }
  }

  onSubmit() {
    this.loading = true;
    this.saveMessage = undefined;
    this.examService.requestExam(this.formData).subscribe({
      next: (response) => {
        this.isSuccess = true;
        this.saveMessage = 'EXAM_REQUEST_SUCCESS';
        setTimeout(() => {
          this.saveMessage = undefined;
          this.router.navigate(['/' + this.userData.role?.toLowerCase(), 'exampreview'], {
            queryParams: { trainingId: this.trainingId }
          });
        }, 3000);
      },
      error: (error) => {
        this.isSuccess = false;
        this.saveMessage = 'EXAM_REQUEST_FAILURE';
        console.error('Error:', error);
        let message = 'EXAM_REQUEST_FAILURE';
        if (error.status === 500 && error.error?.message?.includes('Failed to send email')) {
          message = 'EMAIL_NOTIFICATION_FAILED';
        } else if (error.status === 403) {
          message = 'UNAUTHORIZED_REQUEST';
        } else if (error.status === 404) {
          message = 'TRAINING_NOT_FOUND';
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