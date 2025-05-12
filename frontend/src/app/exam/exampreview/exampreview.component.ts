import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { ExamDTO, ExamResultDTO, SubmittedExamDTO } from '../../types';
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
  currentQuestionIndex: number = 0;
  userAnswers: { [questionId: number]: number[] } = {};
  currentSelections: number[] = [];

  timeRemaining: string = '';
  private timerInterval: any;

  submission: SubmittedExamDTO | undefined;
  examresult: ExamResultDTO | undefined;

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
        this.initializeCurrentSelections();
        console.log(this.exam);
        this.startCountdownTimer(exam.examDuration);
      },
      error: (err) => {
        this.error = 'Failed to load exam data: ' + err;
        this.loading = false;
      }
    });
    
  }



  //initialize current selections for the first question
  private initializeCurrentSelections(): void {
    if (this.exam && this.exam.questions.length > 0) {
      const currentQuestionId = this.exam.questions[0]['id'];
      this.currentSelections = this.userAnswers[currentQuestionId] || [];
    }
  }

  //load selections when changing questions
  private loadQuestionSelections(): void {
    if (!this.exam) return;
    const currentQuestionId = this.exam.questions[this.currentQuestionIndex]['id'];
    this.currentSelections = this.userAnswers[currentQuestionId] || [];
  }

  //toggle checkbox selections
  toggleCurrentSelection(optionId: number): void {
    const index = this.currentSelections.indexOf(optionId);
    if (index === -1) {
      this.currentSelections.push(optionId);
    } else {
      this.currentSelections.splice(index, 1);
    }
  }

  //save current selections and move to next question or submit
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
      //NEXT ISSUE/TIJDELIJK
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



// // selecties aan uit
// toggleCurrentSelection(optionId: number) {
//   const index = this.currentSelections.indexOf(optionId);
//   if (index === -1) {
//     this.currentSelections.push(optionId);
//   } else {
//     this.currentSelections.splice(index, 1);
//   }
// }
//   // selectOption(questionId: number, optionId: number): void {
//   //   this.userAnswers[questionId] = optionId;
//   // }

// // naar voglende vraag
// saveAndGoNext() {
//   const currentQuestionId = this.exam.questions[this.currentQuestionIndex].id;
//   this.userAnswers[currentQuestionId] = [...this.currentSelections];
  
//   if (this.currentQuestionIndex < this.exam.questions.length - 1) {
//     this.currentQuestionIndex++;
//     this.loadQuestion();
//   } else {
//     this.submitExam();
//   }
//   // nextQuestion(): void {
//   //   if (this.currentQuestionIndex < (this.exam?.questions.length ?? 0) - 1) {
//   //     this.currentQuestionIndex++;
//   //   }
//   // }

  submitExam(): void {
    console.log('User submitted answers:', this.userAnswers);
    //ISSUE EXAMENRESULTATEN/FEEDBACK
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

}
