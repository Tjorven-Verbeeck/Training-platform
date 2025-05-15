import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { certificateTemplate, ExamDTO, ExamResultDTO, SubmittedExamDTO } from '../../types';
import {  QuestionDTO, Training } from '../../types';
import { ExamService } from '../exam.service';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService } from '../../auth/auth.service';
import { CertificateService } from '../../certificate/certificate.service';
import { SafeResourceUrl } from '@angular/platform-browser';
import { TrainingService } from '../../training/training.service';
import { SharedModule } from '../../../shared/shared.module';

@Component({
  standalone: true,
  selector: 'app-exampreview',
  imports: [CommonModule, SharedModule],
  templateUrl: './exampreview.component.html',
})

export class ExampreviewComponent implements OnInit {
  exam: ExamDTO | null = null;
  loading: boolean = false;
  error: string | null = null;
  currentQuestionIndex: number = 0;
  userAnswers: { [questionId: number]: number[] } = {};
  currentSelections: number[] = [];

  timeRemaining: string = '';
  private timerInterval: any;

  submission: SubmittedExamDTO | undefined;
  examresult: ExamResultDTO | undefined;
  isGenerating: boolean = false;

  
  createCertificate:  certificateTemplate = { pdfFile: null };
  createdPdfUrl: SafeResourceUrl | null = null;
  langsDict: Map<string, string> = new Map([
    ['en', 'English'],
    ['fr', 'French'],
    ['nl', 'Dutch'],
    ['de', 'German']
  ]);
  selectedLang: string = 'en';
  training: Training | null = null;

  constructor(
    private route: ActivatedRoute,
    private examService: ExamService,
    private authService: AuthService, private certificateService: CertificateService,
    private router: Router,
    private trainingService: TrainingService
  ) {}

  async ngOnInit(): Promise<void> {
    this.selectedLang = localStorage.getItem('selectedLang') || 'en';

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

    await this.examService.generateExam(Number(trainingId), userId).subscribe({
      next: (exam) => {
        this.exam = exam;
        this.loading = false;
        this.initializeCurrentSelections();
        this.startCountdownTimer(exam.examDuration);
      },
      error: (err) => {
        this.error = 'Failed to load exam data: ' + err;
        this.loading = false;
      }
    });
    
    this.trainingService.getActiveTrainingById(Number(trainingId)).subscribe(
      (training) => {
        this.training = training;
      },
      (error) => {
        console.error('Error loading training:', error);
        this.training = null;
      }
    );
  }

  private initializeCurrentSelections(): void {
    if (this.exam && this.exam.questions.length > 0) {
      const currentQuestionId = this.exam.questions[0]['id'];
      this.currentSelections = this.userAnswers[currentQuestionId] || [];
    }
  }

  private loadQuestionSelections(): void {
    if (!this.exam) return;
    const currentQuestionId = this.exam.questions[this.currentQuestionIndex]['id'];
    this.currentSelections = this.userAnswers[currentQuestionId] || [];
  }

  toggleCurrentSelection(optionId: number): void {
    const index = this.currentSelections.indexOf(optionId);
    if (index === -1) {
      this.currentSelections.push(optionId);
    } else {
      this.currentSelections.splice(index, 1);
    }
  }

  saveAndGoNext(): void {
    if (!this.exam) return;

    const currentQuestionId = this.exam.questions[this.currentQuestionIndex]['id'];
    this.userAnswers[currentQuestionId] = [...this.currentSelections];

    if (this.currentQuestionIndex < this.exam.questions.length - 1) {
      this.currentQuestionIndex++;
      this.loadQuestionSelections();
    } else {
      this.submitExam();
    }
  }

startCountdownTimer(durationMinutes: number): void {
  const endTime = new Date().getTime() + durationMinutes * 60 * 1000;

  this.timerInterval = setInterval(() => {
    const now = new Date().getTime();
    const distance = endTime - now;

    if (distance <= 0) {
      this.timeRemaining = '00:00';
      clearInterval(this.timerInterval);

      this.submitExam(); 
      return;
    }

    const minutes = Math.floor((distance % (1000 * 60 * 60)) / (1000 * 60));
    const seconds = Math.floor((distance % (1000 * 60)) / 1000);

    this.timeRemaining = `${this.pad(minutes)}:${this.pad(seconds)}`;
  }, 1000);
}

pad(num: number): string {
  return num < 10 ? '0' + num : '' + num;
}

ngOnDestroy(): void {
  clearInterval(this.timerInterval);
}

  submitExam(): void {
    console.log('User submitted answers:', this.userAnswers);
    this.submission = {
      examId: this.exam!.id,
      userId: this.exam!.userId,
      answers: this.userAnswers,
      submittedAt: new Date().toISOString()
    };

    clearInterval(this.timerInterval);

    this.examService.submitExam(this.submission).subscribe({
      next: (result) => {
        this.examresult = result;
        console.log('Exam result:', result);
      },
      error: (err) => {
        console.error('Failed to submit exam:', err);
      }
    });
  }


create() {
  this.certificateService.createCertificate(this.exam!.id).subscribe((pdfBlob) => {
    this.createCertificate.pdfFile = pdfBlob;

    const blobUrl = URL.createObjectURL(pdfBlob);

    const a = document.createElement('a');
    a.href = blobUrl;
    a.download = 'certificate.pdf';  
    document.body.appendChild(a);    
    a.click();

    document.body.removeChild(a);
    URL.revokeObjectURL(blobUrl);
    this.isGenerating = true;
  });
}

  goToFeedback() {
    if (!this.exam || !this.submission || !this.examresult) {
      this.router.navigate(['/']);
    }
    this.router.navigate(['skipper/examfeedback'], {
      state: { exam: this.exam, submission: this.submission, examresult: this.examresult, training: this.training }
    });
  }

  getTranslation(textObj: any): string {
    const langCode = this.selectedLang;
    const key = 'text' + this.langsDict.get(this.selectedLang);
    return textObj[key] || textObj.textEnglish;
  }

  getQuestionImage(question: QuestionDTO): string | null {
  
  switch(this.selectedLang) {
    case 'de':
      return question['pictureGermanBase64'] ? 'data:image/png;base64,' + question['pictureGermanBase64'] : null;
    case 'fr':
      return question['pictureFrenchBase64'] ? 'data:image/png;base64,' + question['pictureFrenchBase64'] : null;
    case 'nl':
      return question['pictureDutchBase64'] ? 'data:image/png;base64,' + question['pictureDutchBase64'] : null;
    default:
      return question['pictureEnglishBase64'] ? 'data:image/png;base64,' + question['pictureEnglishBase64'] : null;
    }
  }

}
